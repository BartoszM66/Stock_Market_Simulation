package org.bartoszm.stockmarket;

import org.bartoszm.stockmarket.repository.BankStockRepository;
import org.bartoszm.stockmarket.repository.WalletStockRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StockMarketIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BankStockRepository bankRepo;

    @Autowired
    private WalletStockRepository walletStockRepo;

    @BeforeEach
    void setUp() {
        bankRepo.deleteAll();
        walletStockRepo.deleteAll();
    }

    @Test
    void shouldInitializeBankStateAndReturn200() throws Exception {
        String jsonPayload = """
                {
                  "stocks": [
                    {"name": "Apple", "quantity": 10}
                  ]
                }
                """;

        mockMvc.perform(post("/stocks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPayload))
                .andExpect(status().isOk());

        mockMvc.perform(get("/stocks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stocks[0].name").value("Apple"))
                .andExpect(jsonPath("$.stocks[0].quantity").value(10));
    }

    @Test
    void shouldFailToBuyStockWhenBankIsEmpty() throws Exception {
        String jsonPayload = """
                {
                  "type": "buy"
                }
                """;

        mockMvc.perform(post("/wallets/TestWallet/stocks/Apple")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPayload))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldSuccessfullyBuyStock() throws Exception {
        mockMvc.perform(post("/stocks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{ \"stocks\": [{\"name\": \"Tesla\", \"quantity\": 1}] }"));

        String buyPayload = "{ \"type\": \"buy\" }";

        mockMvc.perform(post("/wallets/TestWallet/stocks/Tesla")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buyPayload))
                .andExpect(status().isOk());

        mockMvc.perform(get("/wallets/TestWallet/stocks/Tesla"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(1));
    }
}