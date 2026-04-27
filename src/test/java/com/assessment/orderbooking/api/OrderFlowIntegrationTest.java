package com.assessment.orderbooking.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.assessment.orderbooking.persistence.repository.OrderRepository;
import com.assessment.orderbooking.persistence.repository.PortfolioPositionRepository;
import com.assessment.orderbooking.persistence.repository.TraderRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class OrderFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PortfolioPositionRepository portfolioPositionRepository;

    @Autowired
    private TraderRepository traderRepository;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        portfolioPositionRepository.deleteAll();
        traderRepository.deleteAll();
    }

    @Test
    void shouldPlaceFillOrderAndReturnUpdatedPortfolio() throws Exception {
        mockMvc.perform(post("/api/traders/T001/portfolio/positions")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "stock": "AAPL",
                      "sector": "TECH",
                      "quantity": 100
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.traderId").value("T001"))
            .andExpect(jsonPath("$.quantity").value(100));

        MvcResult orderResult = mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "traderId": "T001",
                      "stock": "AAPL",
                      "sector": "TECH",
                      "quantity": 40,
                      "side": "SELL"
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("PENDING"))
            .andReturn();

        long orderId = readOrderId(orderResult);

        mockMvc.perform(post("/api/orders/{orderId}/fill", orderId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("FILLED"));

        mockMvc.perform(get("/api/traders/T001/portfolio"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.positions.AAPL").value(60))
            .andExpect(jsonPath("$.sectorBreakdown.TECH").value(60));

        mockMvc.perform(get("/api/traders/T001/sector-overlap"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.riskFlag").value("LOW"))
            .andExpect(jsonPath("$.overlaps[0].basket").value("TECH_HEAVY"));
    }

    @Test
    void shouldRejectFourthPendingOrder() throws Exception {
        String orderPayload = """
            {
              "traderId": "T002",
              "stock": "MSFT",
              "sector": "TECH",
              "quantity": 10,
              "side": "BUY"
            }
            """;

        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/api/orders")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(orderPayload))
                .andExpect(status().isCreated());
        }

        mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(orderPayload))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value("Trader T002 already has 3 pending orders."));
    }

    @Test
    void shouldRejectSellWhenTraderDoesNotHoldEnoughShares() throws Exception {
        mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "traderId": "T003",
                      "stock": "NVDA",
                      "sector": "TECH",
                      "quantity": 25,
                      "side": "SELL"
                    }
                    """))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value("Trader T003 does not hold any shares of NVDA."));
    }

    @Test
    void shouldRejectCancellingAlreadyFilledOrder() throws Exception {
        MvcResult orderResult = mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "traderId": "T004",
                      "stock": "JPM",
                      "sector": "FINANCE",
                      "quantity": 5,
                      "side": "BUY"
                    }
                    """))
            .andExpect(status().isCreated())
            .andReturn();

        long orderId = readOrderId(orderResult);

        mockMvc.perform(post("/api/orders/{orderId}/fill", orderId))
            .andExpect(status().isOk());

        mockMvc.perform(post("/api/orders/{orderId}/cancel", orderId))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value("Order %s is FILLED and cannot be cancelled.".formatted(orderId)));
    }

    private long readOrderId(MvcResult result) throws Exception {
        JsonNode jsonNode = objectMapper.readTree(result.getResponse().getContentAsString());
        return jsonNode.get("orderId").asLong();
    }
}
