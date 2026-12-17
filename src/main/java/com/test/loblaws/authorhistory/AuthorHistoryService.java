package com.test.loblaws.authorhistory;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;

@Service
public class AuthorHistoryService {

    private final RestClient restClient;

    public AuthorHistoryService(RestClient.Builder builder){
        this.restClient = builder.baseUrl("https://jsonmock.hackerrank.com/api").build();
    }

    public List<String> getAuthorHistory(String authorName) {
        if(authorName == null || authorName.isBlank()){
            throw new IllegalArgumentException("Author name is mandatory");
        }
        List<String> history = new ArrayList<>();

        //Step1 : Retrieve author article info
        JsonNode authorArticleInfo = restClient.get().uri(
                uriBuilder -> uriBuilder.path("/article_users").
                        queryParam("username", authorName).build()).
                retrieve().body(JsonNode.class);
        if(authorArticleInfo != null){
            JsonNode authorArticleData = authorArticleInfo.path("data");
            if(authorArticleData.isArray()){
                for(JsonNode author: authorArticleData){
                    String about = author.path("about").asText("");
                    if(!about.isBlank()){
                        history.add(about);
                    }
                }
            }
        }

        // Step2 : Retrieve Title Info for the first page
        JsonNode firstPage = getAuthorTitlesPage(authorName, 1);

        populateAuthorTitlesFromPage(firstPage, history);

        // Step3 : Determine the total number of pages
        int totalPages = firstPage.path("total_pages").asInt();

        // Step4 : Retrieve Title Info for all remaining pages
        for(int page=2 ; page<= totalPages; page++){
            JsonNode nextPage = getAuthorTitlesPage(authorName, page);

            if(nextPage!=null){
                populateAuthorTitlesFromPage(nextPage, history);
            }
        }
        return history;
    }

    private void populateAuthorTitlesFromPage(JsonNode authorTitlesPage, List<String> history) {
        if(authorTitlesPage == null){
            return;
        }
        JsonNode authorTitlesData = authorTitlesPage.path("data");
        if(authorTitlesData.isArray()){
            for(JsonNode author : authorTitlesData){
                String title = author.path("title").asText("");
                if(title.isBlank()){
                    title = author.path("story_title").asText("");
                }
                if(!title.isBlank()){
                    history.add(title);
                }
            }
        }
    }

    private JsonNode getAuthorTitlesPage(String authorName, int pageNum) {
       return restClient.get().uri(uriBuilder -> uriBuilder.path("/articles").
               queryParam("author",authorName).queryParam("page",pageNum).build()).
               retrieve().body(JsonNode.class);
    }
}
