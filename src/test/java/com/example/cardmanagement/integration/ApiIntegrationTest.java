package com.example.cardmanagement.integration;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.cardmanagement.client.BinLookupClient;
import com.example.cardmanagement.dto.ExternalBinInfo;
import com.example.cardmanagement.entity.Card;
import com.example.cardmanagement.entity.CardStatus;
import com.example.cardmanagement.entity.CardType;
import com.example.cardmanagement.entity.Cardholder;
import com.example.cardmanagement.exception.ExternalServiceException;
import com.example.cardmanagement.repository.CardRepository;
import com.example.cardmanagement.repository.CardTransactionRepository;
import com.example.cardmanagement.repository.CardholderRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private CardholderRepository cardholderRepository;
    @Autowired
    private CardRepository cardRepository;
    @Autowired
    private CardTransactionRepository cardTransactionRepository;

    @MockBean
    private BinLookupClient binLookupClient;

    @BeforeEach
    void setUp() {
        cardTransactionRepository.deleteAll();
        cardRepository.deleteAll();
        cardholderRepository.deleteAll();
    }

    @Test
    void cardholderCrudLifecycle_worksEndToEnd() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/v1/cardholders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"  Integration User  ",
                                  "icNo":" 900101-01-1000 ",
                                  "email":"  Integration.User@Example.com  ",
                                  "phone":" 0123456789 "
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Integration User"))
                .andExpect(jsonPath("$.email").value("integration.user@example.com"))
                .andReturn();

        Long cardholderId = extractId(createResult);

        mockMvc.perform(get("/api/v1/cardholders/{id}", cardholderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(cardholderId))
                .andExpect(jsonPath("$.email").value("integration.user@example.com"));

        mockMvc.perform(put("/api/v1/cardholders/{id}", cardholderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"Updated User",
                                  "icNo":"910202-02-2000",
                                  "email":"updated.user@example.com",
                                  "phone":"0199988877"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated User"));

        mockMvc.perform(delete("/api/v1/cardholders/{id}", cardholderId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/cardholders/{id}", cardholderId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void deleteCardholder_withExistingCards_returnsBadRequest() throws Exception {
        Cardholder holder = cardholderRepository.save(Cardholder.builder()
                .name("With Card")
                .icNo("900101-05-3333")
                .email("with.card@example.com")
                .phone("0111000111")
                .build());

        cardRepository.save(Card.builder()
                .cardholder(holder)
                .maskedPan("457173******9999")
                .bin("457173")
                .status(CardStatus.ACTIVE)
                .cardType(CardType.DEBIT)
                .build());

        mockMvc.perform(delete("/api/v1/cardholders/{id}", holder.getId()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Cannot delete cardholder with existing cards"));
    }

    @Test
    void cardsEndpoints_supportIssueUpdateStatusAndForcedPagination() throws Exception {
        Cardholder holder = cardholderRepository.save(Cardholder.builder()
                .name("Card Owner")
                .icNo("900101-07-7777")
                .email("card.owner@example.com")
                .phone("0111777888")
                .build());

        MvcResult issueResult = mockMvc.perform(post("/api/v1/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "cardholderId": %d,
                                  "pan":"5123456789012345",
                                  "cardType":"DEBIT"
                                }
                                """.formatted(holder.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maskedPan").value("512345******2345"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andReturn();

        Long cardId = extractId(issueResult);

        mockMvc.perform(get("/api/v1/cards/{id}", cardId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(cardId));

        mockMvc.perform(put("/api/v1/cards/{id}", cardId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "cardType":"CREDIT"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cardType").value("CREDIT"));

        mockMvc.perform(put("/api/v1/cards/{id}/status", cardId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status":"BLOCKED"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("BLOCKED"));

        mockMvc.perform(get("/api/v1/cards?page=0&size=1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(10));

        mockMvc.perform(get("/api/v1/cards?page=-2&size=999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10));
    }

    @Test
    void cardBinInfo_returnsMergedPayload() throws Exception {
        Card card = saveCardWithHolder(CardStatus.ACTIVE, CardType.DEBIT, "400000******6677", "400000");
        when(binLookupClient.lookupBin("400000")).thenReturn(new ExternalBinInfo(
                "400000", "VISA", "Credit", "Traditional", "Sample Bank", "US", "USA", "United States"));

        mockMvc.perform(get("/api/v1/cards/{id}/bin-info", card.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.card.id").value(card.getId()))
                .andExpect(jsonPath("$.binInfo.bin").value("400000"))
                .andExpect(jsonPath("$.binInfo.issuer").value("Sample Bank"));
    }

    @Test
    void cardBinInfo_externalFailure_returnsBadGateway() throws Exception {
        Card card = saveCardWithHolder(CardStatus.ACTIVE, CardType.CREDIT, "521839******4432", "521839");
        when(binLookupClient.lookupBin("521839")).thenThrow(new ExternalServiceException("BIN lookup unreachable"));

        mockMvc.perform(get("/api/v1/cards/{id}/bin-info", card.getId()))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.status").value(502))
                .andExpect(jsonPath("$.message").value("BIN lookup unreachable"));
    }

    @Test
    void transactionsEndpoints_supportRecordFilterAndBlockedValidation() throws Exception {
        Card card = saveCardWithHolder(CardStatus.ACTIVE, CardType.DEBIT, "455612******0198", "455612");

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "cardId": %d,
                                  "amount": 99.50,
                                  "currency":"myr",
                                  "merchantName":"Integration Merchant"
                                }
                                """.formatted(card.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cardId").value(card.getId()))
                .andExpect(jsonPath("$.currency").value("MYR"));

        mockMvc.perform(get("/api/v1/transactions?cardId=%d&page=0&size=1".formatted(card.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.content[0].cardId").value(card.getId()));

        mockMvc.perform(put("/api/v1/cards/{id}/status", card.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status":"BLOCKED"
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "cardId": %d,
                                  "amount": 30.00,
                                  "currency":"MYR",
                                  "merchantName":"Blocked Attempt"
                                }
                                """.formatted(card.getId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Cannot record transaction for blocked card"));
    }

    @Test
    void deleteCard_withExistingTransactions_returnsBadRequest() throws Exception {
        Card card = saveCardWithHolder(CardStatus.ACTIVE, CardType.DEBIT, "411111******2222", "411111");

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "cardId": %d,
                                  "amount": 12.20,
                                  "currency":"MYR",
                                  "merchantName":"Has Txn"
                                }
                                """.formatted(card.getId())))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/v1/cards/{id}", card.getId()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Cannot delete card with existing transactions"));
    }

    @Test
    void validationAndNotFoundErrors_returnStructuredBody() throws Exception {
        mockMvc.perform(post("/api/v1/cardholders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"",
                                  "icNo":"123",
                                  "email":"invalid-email",
                                  "phone":""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.name").exists())
                .andExpect(jsonPath("$.validationErrors.email").exists())
                .andExpect(jsonPath("$.path").value("/api/v1/cardholders"));

        mockMvc.perform(get("/api/v1/cards/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/api/v1/cards/999999"));
    }

    @Test
    void duplicateCardholderEmail_returnsConflict() throws Exception {
        mockMvc.perform(post("/api/v1/cardholders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"User One",
                                  "icNo":"990101-01-1001",
                                  "email":"duplicate@example.com",
                                  "phone":"0101000100"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/cardholders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"User Two",
                                  "icNo":"990101-01-1002",
                                  "email":"DUPLICATE@example.com",
                                  "phone":"0101000101"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Cardholder email already exists"));
    }

    @Test
    void malformedPayloadAndUnknownRoute_returnClientErrorsNot500() throws Exception {
        Card card = saveCardWithHolder(CardStatus.ACTIVE, CardType.DEBIT, "455612******0198", "455612");

        mockMvc.perform(put("/api/v1/cards/{id}/status", card.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status":"NOT_A_REAL_STATUS"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Malformed request body"));

        mockMvc.perform(get("/favicon.ico"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Resource not found"));
    }

    @Test
    void listTransactions_withUnknownCardId_returnsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/transactions?cardId=99999&page=0&size=10"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Card not found for id=99999"));
    }

    private Card saveCardWithHolder(CardStatus status, CardType cardType, String maskedPan, String bin) {
        Cardholder holder = cardholderRepository.save(Cardholder.builder()
                .name("Holder")
                .icNo("920202-08-8888")
                .email(maskedPan.replace("*", "x") + "@example.com")
                .phone("0112333444")
                .build());
        return cardRepository.save(Card.builder()
                .cardholder(holder)
                .maskedPan(maskedPan)
                .bin(bin)
                .status(status)
                .cardType(cardType)
                .build());
    }

    private Long extractId(MvcResult result) throws Exception {
        String payload = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        JsonNode root = objectMapper.readTree(payload);
        return root.get("id").asLong();
    }
}
