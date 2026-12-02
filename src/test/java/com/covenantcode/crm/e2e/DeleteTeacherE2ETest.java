package com.covenantcode.crm.e2e;


import java.util.List;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


public class DeleteTeacherE2ETest extends BaseE2ETest {

    private Faker faker;

    @BeforeEach
    void setUp() {
        this.faker = new Faker();
    }

    // Позитивные тесты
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

    // Негативные тесты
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

    @Test
    @DisplayName("DELETE /teachers/{id} удаление с несуществующим id (например: 55555)")
    void deleteTeacher_withNonExistentId_returns404() {
        //Given:
        var teacherId = 55555;
        String adminToken = adminToken();
        //When:
        api.as(adminToken)
                .delete("/teachers/{id}", teacherId)
                //Then:
                .then()
                .spec(ERROR_RESPONSE)
                .statusCode(404);
    }

    @Disabled("BUG #3: DELETE /teachers/{id}, id (например aaaa) нельзя перевести в Long. Вместо 400 возвращает 500")
    @Test
    @DisplayName("DELETE /teachers/{id} удаление с некорректным id (например: aaaa) -> 400")
    void deleteTeacher_withIncorrectId_returns400() {
        //Given:
        var teacherId = "aaaa";
        String adminToken = adminToken();
        //When:
        api.as(adminToken)
                .delete("/teachers/{id}", teacherId)
                //Then:
                .then()
                .spec(ERROR_RESPONSE)
                .statusCode(400);
    }

    @Test
    @DisplayName("DELETE /teachers/{id} удаление менеджером, учитель не удален GET /teachers/{id} -> 200")
    void deleteTeacher_manager_returns403() {
        //Given:
        String emailManager = faker.internet().emailAddress();
        String password = "123456789";
        var manager = api.registerManager(emailManager, password);
        var managerToken = manager.token();

        String adminToken = adminToken();
        String emailTeacher = faker.internet().emailAddress();
        var teacherId = api.createTeacher(adminToken, emailTeacher, password);
        //When:
        api.as(managerToken)
                .delete("/teachers/{id}", teacherId)
                //Then:
                .then()
                .statusCode(403);
        api.as(adminToken)
                .get("/teachers/{id}", teacherId)
                .then()
                .statusCode(200);
    }

    @Test
    @DisplayName("DELETE /teachers/{id} удаление учителя админом с недействительным токеном -> 401")
    void deleteTeacher_tokenAdminNotValid_returns401() {
        //Given:
        String adminToken = adminToken();
        String invalidToken = "12345ckhkjgjhsjdf";
        String email = faker.internet().emailAddress();
        String password = "123456789";
        var teacherId = api.createTeacher(adminToken, email, password);
        //When:
        api.as(invalidToken)
                .delete("/teachers/{id}", teacherId)
                //Then:
                .then()
                .statusCode(401);
        api.as(adminToken)
                .get("/teachers/{id}", teacherId)
                .then()
                .statusCode(200);
    }

    @Test
    @DisplayName("Попытка удаления учителя при наличии группы -> 409, get -> 200")
    void deleteTeacher_withGroup_returns409() {
        //Given:
        String adminToken = adminToken();
        String email = faker.internet().emailAddress();
        String password = "123456789";

        var teacherId = api.createTeacher(adminToken, email, password);
        var courseId = api.createCourse(adminToken, "Java");
        api.createGroup(adminToken, "Group1", courseId, teacherId, List.of());

        //When:
        api.as(adminToken)
                .delete("/teachers/{id}", teacherId)
                //Then:
                .then()
                .statusCode(409);
        api.as(adminToken)
                .get("/teachers/{id}", teacherId)
                .then()
                .statusCode(200);
    }

    @Test
    @DisplayName("DELETE /teachers/{id} по id менеджера -> 404, менеджер не удален, login -> 200")
    void deleteTeachers_whereIdManager_returns404() {
        //Given:
        String emailManager = faker.internet().emailAddress();
        String password = "123456789";
        var manager = api.registerManager(emailManager, password);
        var managerId = manager.id();


        String adminToken = adminToken();
        //When:
        api.as(adminToken)
                .delete("/teachers/{id}", managerId)
        //Then:
                .then()
                .spec(ERROR_RESPONSE)
                .statusCode(404);
        //Проверяем что менеджер не удален
        api.login(emailManager, password);
    }

}
