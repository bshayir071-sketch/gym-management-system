package com.gym.management;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.gym.management.controller.GlobalModelAttributes;
import com.gym.management.controller.PaymentApiController;
import com.gym.management.dto.PaymentResponse;
import com.gym.management.service.PaymentService;

@WebMvcTest(
        controllers = PaymentApiController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = GlobalModelAttributes.class
        )
)
class PaymentApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PaymentService paymentService;

    @Test
    @WithMockUser(username = "reception", roles = "RECEPTIONIST")
    void apiReturnsMemberPaymentsAsJson() throws Exception {
        PaymentResponse response = new PaymentResponse();
        response.setPaymentId(1L);
        response.setSubscriptionId(3L);
        response.setMemberId(7L);
        response.setMemberName("Sara Ahmed");
        response.setAmount(new BigDecimal("150.00"));
        response.setPaymentMethod("CASH");
        response.setPaymentDate(LocalDate.of(2026, 11, 26));

        when(paymentService.findPaymentResponsesByMember(7L))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/members/7/payments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].paymentId").value(1))
                .andExpect(jsonPath("$[0].memberId").value(7))
                .andExpect(jsonPath("$[0].memberName").value("Sara Ahmed"))
                .andExpect(jsonPath("$[0].amount").value(150.00))
                .andExpect(jsonPath("$[0].paymentMethod").value("CASH"));
    }
}
