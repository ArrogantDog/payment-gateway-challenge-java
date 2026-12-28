package com.checkout.payment.gateway.filter;

import com.checkout.payment.gateway.exception.PaymentGatewayError;
import com.checkout.payment.gateway.exception.PaymentGatewayException;
import com.checkout.payment.gateway.model.ErrorResponse;
import com.checkout.payment.gateway.model.ErrorDetail;
import com.checkout.payment.gateway.service.MockOAuthTokenService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class WhiteListCheckFilter extends OncePerRequestFilter {
  private static final Set<String> WHITE_LIST_APPS = Set.of(
      "ebay-app",
      "amazon-app",
      "apple-app");

  @Autowired
  private MockOAuthTokenService tokenService;

  @Autowired
  private ObjectMapper objectMapper;

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    return !request.getRequestURI().startsWith("/payment_gateway/");
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request,
      HttpServletResponse response,
      FilterChain filterChain) throws ServletException, IOException {
    try {
      String applicationId = tokenService.authenticate(request.getHeader("Authorization"));
      if (!WHITE_LIST_APPS.contains(applicationId)) {
        throw new PaymentGatewayException(
            PaymentGatewayError.CLIENT_NOT_ALLOWED_ERROR,
            "Client is not included in the payment gateway whitelist");
      }

      filterChain.doFilter(request, response);
    } catch (PaymentGatewayException exception) {
      PaymentGatewayError error = exception.getError();
      response.setStatus(error.getHttpStatus().value());
      response.setContentType(MediaType.APPLICATION_JSON_VALUE);
      objectMapper.writeValue(
          response.getWriter(),
          new ErrorResponse()
              .error(new ErrorDetail()
                  .errorId(String.valueOf(error.getCode()))
                  .errorName(error.name())
                  .domain("PAYMENT_GATEWAY")
                  .message(exception.getMessage())));
    }
  }
}
