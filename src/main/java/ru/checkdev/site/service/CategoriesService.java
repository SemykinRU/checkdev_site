package ru.checkdev.site.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.checkdev.site.domain.Category;
import ru.checkdev.site.dto.CategoryDTO;
import ru.checkdev.site.dto.InterviewDTO;
import ru.checkdev.site.dto.TopicIdNameDTO;
import ru.checkdev.site.exceptions.MockApiServiceException;
import ru.checkdev.site.util.RestAuthCall;

import java.util.*;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Slf4j
public class CategoriesService {

    private final TopicsService topicsService;
    private final InterviewsService interviewsService;
    private final ServiceUriProvider uriProvider;
    private static final String SERVICE_ID = "desc";
    private static final String DIRECT_SINGLE = "/category/";
    private static final String DIRECT_MULTIPLE = "/categories/";

    public List<CategoryDTO> getAll() throws JsonProcessingException {
        var text = new RestAuthCall(String
                .format("%s%s", uriProvider.getUri(SERVICE_ID), DIRECT_MULTIPLE))
                .get();
        var mapper = new ObjectMapper();
        return mapper.readValue(text, new TypeReference<>() {
        });
    }

    public List<CategoryDTO> getPopularFromDesc() throws JsonProcessingException {
        var text = new RestAuthCall(String
                .format("%s%smost_pop", uriProvider.getUri(SERVICE_ID), DIRECT_MULTIPLE))
                .get();
        var mapper = new ObjectMapper();
        return mapper.readValue(text, new TypeReference<>() {
        });
    }

    public CategoryDTO create(String token, CategoryDTO category) throws JsonProcessingException {
        var mapper = new ObjectMapper();
        var out = new RestAuthCall(String
                .format("%s%s", uriProvider.getUri(SERVICE_ID), DIRECT_SINGLE))
                .post(
                token,
                mapper.writeValueAsString(category)
        );
        return mapper.readValue(out, CategoryDTO.class);
    }

    public void update(String token, CategoryDTO category) throws JsonProcessingException {
        var mapper = new ObjectMapper();
        new RestAuthCall(String.format("%s%s", uriProvider.getUri(SERVICE_ID), DIRECT_SINGLE))
                .put(
                token,
                mapper.writeValueAsString(category)
        );
    }

    public List<CategoryDTO> getAllWithTopics() throws JsonProcessingException {
        var categoriesDTO = getAll();
        setCountInterview(categoriesDTO);
        return categoriesDTO;
    }

    public List<CategoryDTO> getMostPopular() throws JsonProcessingException {
        var categoriesDTO = getPopularFromDesc();
        setCountInterview(categoriesDTO);
        return categoriesDTO;
    }

    private void setCountInterview(List<CategoryDTO> categoriesDTO) throws JsonProcessingException {
        for (var categoryDTO : categoriesDTO) {
            var listTopicId = getAllWithTopicsCount(categoryDTO);
            categoryDTO.setTopicsIds(listTopicId);
        }
        countInterview(categoriesDTO);
    }

    public String getNameById(List<CategoryDTO> list, int id) {
        String result = "";
        for (CategoryDTO category : list) {
            if (id == category.getId()) {
                result = category.getName();
                break;
            }
        }
        return result;
    }

    /**
     * Метод находит List TopicId для определенной категории
     *
     * @param categoryDTO categoryDTO
     * @return List TopicId для определенной категории
     * @throws JsonProcessingException
     */
    public List<Integer> getAllWithTopicsCount(CategoryDTO categoryDTO) throws JsonProcessingException {
        return topicsService.getTopicIdNameDtoByCategory(categoryDTO.getId())
                .stream()
                .map(TopicIdNameDTO::getId)
                .collect(Collectors.toList());
    }

    /**
     * Метод находит количество интервью для List categoriesDTO
     */
    public void countInterview(final List<CategoryDTO> categoriesDTO) {
        List<InterviewDTO> listInterview;
        try {
            listInterview = interviewsService.getNewInterviews();
        } catch (MockApiServiceException e) {
            categoriesDTO.forEach(categoryDTO -> categoryDTO.setInterviewUnavailable(true));
            return;
        }
        final Map<Integer, Long> countTopicId = interviewsService.getCountTopicIdsByInInterviewDTOs(listInterview);
        for (CategoryDTO categoryDTO : categoriesDTO) {
            long count = 0;
            for (Integer topicsId : categoryDTO.getTopicsIds()) {
                count += countTopicId.getOrDefault(topicsId, 0L);
            }
            categoryDTO.setCountInterview(count);
        }
    }

    /**
     * Метод возвращает категорию по id
     *
     * @param categoryId int ID Category ID
     * @return Optional<Category>
     */
    public Optional<Category> getById(int categoryId) {
        Optional<Category> result = Optional.empty();
        try {
            var text = new RestAuthCall(String
                    .format("%s%s%d", uriProvider.getUri(SERVICE_ID), DIRECT_SINGLE, categoryId))
                    .get();
            var mapper = new ObjectMapper();
            result = Optional.of(mapper.readValue(text, new TypeReference<>() {
            }));
        } catch (Exception e) {
            log.error("API category service not found, error:{}", e.getMessage());
        }
        return result;
    }
}
