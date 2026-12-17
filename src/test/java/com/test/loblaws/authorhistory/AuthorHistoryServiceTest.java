package com.test.loblaws.authorhistory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class AuthorHistoryServiceTest {

    private static final String BASE_URL =
            "https://jsonmock.hackerrank.com/api";

    private MockRestServiceServer mockServer;
    private AuthorHistoryService authorHistoryService;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();

        mockServer = MockRestServiceServer.bindTo(builder).build();

        authorHistoryService = new AuthorHistoryService(builder);
    }

    @Test
    void shouldReturnAuthorAboutAndArticleTitles() {

        mockServer.expect(requestTo(
                        BASE_URL + "/article_users?username=john"))
                .andRespond(withSuccess("""
                        {
                          "data": [
                            {
                              "about": "Java Developer"
                            }
                          ]
                        }
                        """, MediaType.APPLICATION_JSON));

        mockServer.expect(requestTo(
                        BASE_URL + "/articles?author=john&page=1"))
                .andRespond(withSuccess("""
                        {
                          "total_pages": 1,
                          "data": [
                            {
                              "title": "Spring Boot Basics"
                            },
                            {
                              "title": "Microservices Architecture"
                            }
                          ]
                        }
                        """, MediaType.APPLICATION_JSON));

        List<String> result =
                authorHistoryService.getAuthorHistory("john");

        assertEquals(3, result.size());
        assertEquals("Java Developer", result.get(0));
        assertEquals("Spring Boot Basics", result.get(1));
        assertEquals("Microservices Architecture", result.get(2));

        mockServer.verify();
    }

    @Test
    void shouldReturnEmptyListWhenNoAuthorOrArticlesFound() {

        mockServer.expect(requestTo(
                        BASE_URL + "/article_users?username=john"))
                .andRespond(withSuccess("""
                        {
                          "data": []
                        }
                        """, MediaType.APPLICATION_JSON));

        mockServer.expect(requestTo(
                        BASE_URL + "/articles?author=john&page=1"))
                .andRespond(withSuccess("""
                        {
                          "total_pages": 1,
                          "data": []
                        }
                        """, MediaType.APPLICATION_JSON));

        List<String> result =
                authorHistoryService.getAuthorHistory("john");

        assertNotNull(result);
        assertTrue(result.isEmpty());

        mockServer.verify();
    }

    @Test
    void shouldUseStoryTitleWhenTitleIsEmpty() {

        mockServer.expect(requestTo(
                        BASE_URL + "/article_users?username=john"))
                .andRespond(withSuccess("""
                        {
                          "data": []
                        }
                        """, MediaType.APPLICATION_JSON));

        mockServer.expect(requestTo(
                        BASE_URL + "/articles?author=john&page=1"))
                .andRespond(withSuccess("""
                        {
                          "total_pages": 1,
                          "data": [
                            {
                              "title": "",
                              "story_title": "Fallback Story Title"
                            }
                          ]
                        }
                        """, MediaType.APPLICATION_JSON));

        List<String> result =
                authorHistoryService.getAuthorHistory("john");

        assertEquals(1, result.size());
        assertEquals("Fallback Story Title", result.get(0));

        mockServer.verify();
    }

    @Test
    void shouldPreferTitleWhenBothTitlesAreAvailable() {

        mockServer.expect(requestTo(
                        BASE_URL + "/article_users?username=john"))
                .andRespond(withSuccess("""
                        {
                          "data": []
                        }
                        """, MediaType.APPLICATION_JSON));

        mockServer.expect(requestTo(
                        BASE_URL + "/articles?author=john&page=1"))
                .andRespond(withSuccess("""
                        {
                          "total_pages": 1,
                          "data": [
                            {
                              "title": "Main Article Title",
                              "story_title": "Alternative Story Title"
                            }
                          ]
                        }
                        """, MediaType.APPLICATION_JSON));

        List<String> result =
                authorHistoryService.getAuthorHistory("john");

        assertEquals(1, result.size());
        assertEquals("Main Article Title", result.get(0));

        mockServer.verify();
    }

    @Test
    void shouldSkipArticlesWhenBothTitlesAreMissingOrEmpty() {

        mockServer.expect(requestTo(
                        BASE_URL + "/article_users?username=john"))
                .andRespond(withSuccess("""
                        {
                          "data": []
                        }
                        """, MediaType.APPLICATION_JSON));

        mockServer.expect(requestTo(
                        BASE_URL + "/articles?author=john&page=1"))
                .andRespond(withSuccess("""
                        {
                          "total_pages": 1,
                          "data": [
                            {
                              "title": "",
                              "story_title": ""
                            },
                            {
                              "title": null,
                              "story_title": null
                            },
                            {
                              "title": "Valid Article"
                            }
                          ]
                        }
                        """, MediaType.APPLICATION_JSON));

        List<String> result =
                authorHistoryService.getAuthorHistory("john");

        assertEquals(1, result.size());
        assertEquals("Valid Article", result.get(0));

        mockServer.verify();
    }

    @Test
    void shouldFetchArticlesFromAllPages() {

        mockServer.expect(requestTo(
                        BASE_URL + "/article_users?username=john"))
                .andRespond(withSuccess("""
                        {
                          "data": []
                        }
                        """, MediaType.APPLICATION_JSON));

        mockServer.expect(requestTo(
                        BASE_URL + "/articles?author=john&page=1"))
                .andRespond(withSuccess("""
                        {
                          "total_pages": 2,
                          "data": [
                            {
                              "title": "Article From Page 1"
                            }
                          ]
                        }
                        """, MediaType.APPLICATION_JSON));

        mockServer.expect(requestTo(
                        BASE_URL + "/articles?author=john&page=2"))
                .andRespond(withSuccess("""
                        {
                          "total_pages": 2,
                          "data": [
                            {
                              "title": "Article From Page 2"
                            }
                          ]
                        }
                        """, MediaType.APPLICATION_JSON));

        List<String> result =
                authorHistoryService.getAuthorHistory("john");

        assertEquals(2, result.size());
        assertEquals("Article From Page 1", result.get(0));
        assertEquals("Article From Page 2", result.get(1));

        mockServer.verify();
    }

    @Test
    void shouldThrowExceptionWhenAuthorNameIsNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> authorHistoryService.getAuthorHistory(null)
        );

        mockServer.verify();
    }

    @Test
    void shouldThrowExceptionWhenAuthorNameIsBlank() {

        assertThrows(
                IllegalArgumentException.class,
                () -> authorHistoryService.getAuthorHistory("   ")
        );

        mockServer.verify();
    }
}