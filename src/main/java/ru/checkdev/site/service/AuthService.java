package ru.checkdev.site.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import ru.checkdev.site.dto.Role;
import java.util.ArrayList;
import ru.checkdev.site.dto.ProfileDTO;
import ru.checkdev.site.dto.UserInfoDTO;
import ru.checkdev.site.exception.AuthApiException;
import ru.checkdev.site.util.RestAuthCall;

import java.util.Map;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {

    private final ServiceUriProvider uriProvider;
    private final RestTemplate authRestTemplate;
    private static final String SERVICE_ID = "auth";
    private static final String AUTH_API_UNAUTHORIZED_ERROR = "Ошибка авторизации пользователя! %s";

    public UserInfoDTO userInfo(String token) throws JsonProcessingException {
        var headers = new HttpHeaders();
        headers.setBearerAuth(token);
        var response = authRestTemplate.exchange(uriProvider.getUri(SERVICE_ID) + "/user",
                HttpMethod.GET, new HttpEntity<>(headers), String.class);
        var body = new ObjectMapper().readTree(response.getBody());
        var user = new UserInfoDTO();
        user.setId(body.path("id").asInt());
        user.setUsername(body.path("username").asText());
        user.setEmail(body.path("email").asText());
        var roles = new ArrayList<Role>();
        body.path("roles").forEach(role -> roles.add(new Role(0, role.asText())));
        user.setRoles(roles);
        return user;
    }

    public String token(Map<String, String> params) throws JsonProcessingException {
        try {
            var response = authRestTemplate.postForObject(uriProvider.getUri(SERVICE_ID) + "/login",
                    params, String.class);
            return new ObjectMapper().readTree(response).path("access_token").asText();
        } catch (HttpClientErrorException.Unauthorized exception) {
            return "";
        }
    }

    public void register(String username, String email, String password, boolean privacy) {
        authRestTemplate.postForEntity(uriProvider.getUri(SERVICE_ID) + "/registration",
                Map.of("username", username, "email", email, "password", password, "privacy", privacy), String.class);
    }

    /**
     * Метод проверяет доступность сервера Auth.
     *
     * @return String body
     */
    public boolean getPing() {
        var result = false;
        try {
            result = !new RestAuthCall(String
                    .format("%s/ping", uriProvider.getUri(SERVICE_ID)))
                    .get().isEmpty();
        } catch (Exception e) {
            log.error("Get PING from API Auth error: {}", e.getMessage());
        }
        return result;
    }

    public ProfileDTO findById(int id) throws JsonProcessingException {
        var text = new RestAuthCall(String
                .format("%s/profiles/%d", uriProvider.getUri(SERVICE_ID), id)).get();
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(text, new TypeReference<>() {
        });
    }

    public Optional<UserInfoDTO> getUserByToken(final String token) throws JsonProcessingException {
        if (token == null) {
            return Optional.empty();
        }
        final Optional<UserInfoDTO> userInfoDTO;
        try {
            userInfoDTO = Optional.ofNullable(userInfo(token));
        } catch (HttpClientErrorException.Unauthorized e) {
            log.error(String.format(AUTH_API_UNAUTHORIZED_ERROR, e.getMessage()), e);
            throw new AuthApiException(String.format(AUTH_API_UNAUTHORIZED_ERROR, e.getMessage()), e);
        }
        return userInfoDTO;
    }
}
