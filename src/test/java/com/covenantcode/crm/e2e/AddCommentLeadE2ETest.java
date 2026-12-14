package com.covenantcode.crm.e2e;

import java.util.Map;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class AddCommentLeadE2ETest extends BaseE2ETest {
    private Faker faker;

    @BeforeEach
    public void setUp() {
        this.faker = new Faker();
    }


    @Disabled("BUG #9: При выполнении запроса POST /leads/{id}/comments (пустой комментарий) возвращается 500 вместо 400")
    @Test
    @DisplayName("Добавление пустого комментария к лиду POST /leads/{id}/comments -> 400")
    void addInvalidCommentLead_returns400() {
        //Given:
        String adminToken = adminToken();
        String leadName = faker.name().firstName();
        var leadId = api.createLead(adminToken, leadName, null);
        //When:
        api.as(adminToken)
                .body(Map.of("text", ""))
                .post("/leads/{id}/comments", leadId)
                //Then:
                .then()
                .spec(ERROR_RESPONSE)
                .statusCode(400);
    }
}
