package com.tyler.shared_wallet.security;

import com.tyler.shared_wallet.user.UserRepo;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import jakarta.servlet.DispatcherType;
import java.util.List;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

  @Bean
  public UserDetailsService userDetailsService(UserRepo repo) {

    return account -> {
      var user =
          repo.findByAccount(account).orElseThrow(() -> new UsernameNotFoundException("帳號或密碼錯誤"));

      return new CurrentUser(user);
    };
  }

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

    return http.authorizeHttpRequests(auth ->
            auth.dispatcherTypeMatchers(DispatcherType.ERROR)
                .permitAll()
                .requestMatchers(
                    "/csrf",
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/v3/api-docs",
                    "/v3/api-docs/**")
                .permitAll()
                .requestMatchers(HttpMethod.POST, "/api/users")
                .permitAll()
                .anyRequest()
                .authenticated())
        .csrf(csrf -> csrf.spa())
        .formLogin(form ->
            form.usernameParameter("account")
                .successHandler((request, response, authentication) -> response.setStatus(204))
                .failureHandler((request, response, authentication) -> response.setStatus(401))
                .permitAll())
        .build();
  }

  @Bean
  public OpenApiCustomizer loginFormDocumentation() {
    return openApi -> {
      ObjectSchema loginFields = new ObjectSchema();
      loginFields.addProperty("account", new StringSchema());
      loginFields.addProperty("password", new StringSchema().format("password"));
      loginFields.setRequired(List.of("account", "password"));

      RequestBody loginBody =
          new RequestBody()
              .required(true)
              .content(
                  new Content()
                      .addMediaType(
                          "application/x-www-form-urlencoded",
                          new MediaType().schema(loginFields)));

      Operation login =
          new Operation()
              .summary("登入")
              .requestBody(loginBody)
              .responses(
                  new ApiResponses()
                      .addApiResponse("204", new ApiResponse().description("登入成功"))
                      .addApiResponse("401", new ApiResponse().description("帳密錯誤"))
                      .addApiResponse("403", new ApiResponse().description("CSRF 驗證失敗")));

      openApi.path("/login", new PathItem().post(login));
    };
  }
}
