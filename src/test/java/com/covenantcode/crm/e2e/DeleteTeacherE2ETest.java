package com.covenantcode.crm.e2e;


import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class DeleteTeacherE2ETest extends BaseE2ETest {

    private Faker faker;

    @BeforeEach
    void setUp() {
        this.faker = new Faker();
    }

    @Test
    @DisplayName("DELETE /teachers/{id} удаление ->204, GET /teachers/{id} -> 404")
    void deleteTeacher_returns204_thenGetReturns404() {
        //Given:
        String email = faker.internet().emailAddress();
        String adminToken = adminToken();
        String password = "123456789";
        var teacherId = api.createTeacher(adminToken, email, password);
        //When:
        api.as(adminToken)
                .delete("/teachers/{id}", teacherId)
                //Then:
                .then()
                .statusCode(204);
        api.as(adminToken)
                .get("/teachers/{id}", teacherId)
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("DELETE /teachers/{id} повторное удаление ->404")
    void secondDeleteTeacher_returns404() {
        //Given:
        String email = faker.internet().emailAddress();
        String adminToken = adminToken();
        String password = "123456789";
        var teacherId = api.createTeacher(adminToken, email, password);

        api.as(adminToken)
                .delete("/teachers/{id}", teacherId)
                .then()
                .statusCode(204);
        //When:
        api.as(adminToken)
                .delete("/teachers/{id}", teacherId)
                //Then:
                .then()
                .statusCode(404);
    }

}
