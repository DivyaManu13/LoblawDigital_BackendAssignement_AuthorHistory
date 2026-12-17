package com.test.loblaws.authorhistory;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("api/authors")
public class AuthorHistoryController {
    private final AuthorHistoryService service;

    public AuthorHistoryController(AuthorHistoryService service){
        this.service = service;
    }

    @GetMapping("{authorName}/history")
    public List<String> getAuthorHistory(@PathVariable String authorName){
        return service.getAuthorHistory(authorName);
    }

}
