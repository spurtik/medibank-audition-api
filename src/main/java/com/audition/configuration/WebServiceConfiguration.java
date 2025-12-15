package com.audition.configuration;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Locale;
import lombok.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


@Configuration
public class WebServiceConfiguration implements WebMvcConfigurer {

    private static final String YEAR_MONTH_DAY_PATTERN = "yyyy-MM-dd";

    @Bean
    public ObjectMapper objectMapper() {

        final ObjectMapper mapper = new ObjectMapper();

        // 1. Use yyyy-MM-dd for dates
        mapper.setDateFormat(new SimpleDateFormat(YEAR_MONTH_DAY_PATTERN, Locale.US));

        // 2. Do not fail on unknown JSON properties
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        // 3. Use camelCase (default in Jackson, but we enforce it explicitly)
        mapper.setPropertyNamingStrategy(PropertyNamingStrategies.LOWER_CAMEL_CASE);

        // 4. Exclude null and empty values from serialization
        mapper.setSerializationInclusion(JsonInclude.Include.NON_EMPTY);

        // 5. Do not write dates as timestamps
        mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

        return mapper;
    }

    @Bean
    public RestTemplate restTemplate(final ObjectMapper customObjectMapper) {

        final RestTemplate restTemplate = new RestTemplate(
            new BufferingClientHttpRequestFactory(createClientFactory()));

        // 1. Use custom ObjectMapper
        final MappingJackson2HttpMessageConverter converter =
            new MappingJackson2HttpMessageConverter(customObjectMapper);

        restTemplate.getMessageConverters()
            .removeIf(c -> c instanceof MappingJackson2HttpMessageConverter);

        restTemplate.getMessageConverters().add(0, converter);

        // 2. Add logging interceptor
        restTemplate.getInterceptors().add(new LoggingInterceptor());

        return restTemplate;
    }

    private ClientHttpRequestFactory createClientFactory() {
        return new SimpleClientHttpRequestFactory();
    }

    private static class LoggingInterceptor implements ClientHttpRequestInterceptor {

        private static final Logger LOG = LoggerFactory.getLogger(LoggingInterceptor.class);

        @Override
        @NonNull
        public ClientHttpResponse intercept(
            @NonNull final HttpRequest request,
            final byte @NonNull [] body,
            @NonNull final ClientHttpRequestExecution execution) throws IOException {

            logRequest(request, body);

            final ClientHttpResponse response = execution.execute(request, body);

            logResponse(response);

            return response;
        }

        private void logRequest(final HttpRequest request, final byte[] body) {
            if (LOG.isDebugEnabled()) {
                LOG.debug("REST Request: method={}, uri={}, headers={}, body={}",
                    request.getMethod(),
                    request.getURI(),
                    request.getHeaders(),
                    new String(body, StandardCharsets.UTF_8));
            }
        }

        private void logResponse(final ClientHttpResponse response) throws IOException {
            if (LOG.isDebugEnabled()) {
                final String responseBody = new String(response.getBody().readAllBytes(), StandardCharsets.UTF_8);

                LOG.debug("REST Response: status={}, headers={}, body={}",
                    response.getStatusCode(),
                    response.getHeaders(),
                    responseBody);
            }
        }
    }


}
