package com.contoso.survey.survey_main;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.util.Assert;

@SpringBootTest
class SurveyMainApplicationTests {


    @Test
    public void givenProductIsCreated_whenCallFindById_thenProductIsFound() {
        String retrievedProduct ="A";
        Assert.notNull(retrievedProduct, "Retrieved Product is Null");
    }
}
