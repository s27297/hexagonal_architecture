package com.pjatk.project1.it;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Date;
import java.util.Map;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@Testcontainers
class UsersTest {
    static MongoDBContainer mongo = new MongoDBContainer("mongo:7");
    String baseUrl = "http://localhost:8080/users";
    @DynamicPropertySource
    static void mongoProps(DynamicPropertyRegistry r) {
        mongo.start();
        r.add("spring.data.mongodb.uri", mongo::getReplicaSetUrl);
    }
    @Autowired MongoTemplate mongoTemplate;


    @BeforeEach
    void seed() {
        mongoTemplate.getDb().drop();

        var col = mongoTemplate.getDb().getCollection("users");

        // AC/DC z jednym albumem i jednym utworem
        var acdc = new org.bson.Document()
                .append("name", "AC/DC")
                .append("surname", "AC/DC")
                .append("date_of_birth", new Date())
                .append("date_of_joining", new Date())
                .append("login", "AC/DC")
                .append("email", "AC/DC")
                .append("numer_telefonu", "AC/DC")
                .append("type", "AC/DC")
                .append("sprawnosci", java.util.List.of(
                        new org.bson.Document()
                                .append("source_id",1)
                                .append("sprawnosc_type", "dzwekowe")
                                .append("sprawnosc_name", "AC/DC")
                ))
                .append("payments", java.util.List.of(
                        new org.bson.Document()
                                .append("sorce_id", 1)
                                .append("nazwa", "123213232dvsd32e")
                                .append("quantity", 2.3)

                                .append("date",new Date())
                ));

        var aerosmith = new org.bson.Document()
                .append("name", "Aerosmith")
                .append("surname", "Aerosmith")
                .append("date_of_birth", new Date())
                .append("date_of_joining", new Date())
                .append("login", "Aerosmith")
                .append("email", "Aerosmith")
                .append("numer_telefonu", "Aerosmith")
                .append("type", "Aerosmith")
                .append("sprawnosci", java.util.List.of(
                ))
                .append("payments", java.util.List.of(
                ));

        var daftPunk = new org.bson.Document()
                .append("name", "Daft Punk")
                .append("surname", "Daft Punk")
                .append("date_of_birth", new Date())
                .append("date_of_joining", new Date())
                .append("login", "Daft Punk")
                .append("email", "Daft Punk")
                .append("numer_telefonu", "Daft Punk")
                .append("type", "Daft Punk")
                .append("sprawnosci", java.util.List.of(
                        new org.bson.Document()
                                .append("source_id",1)
                                .append("sprawnosc_type", "dzwekowe")
                                .append("sprawnosc_name", "Daft Punk")
                ))
                .append("payments", java.util.List.of(
                        new org.bson.Document()
                                .append("sorce_id", 1)
                                .append("nazwa", "123213232dvsd32e")
                                .append("quantity", 2.3)

                                .append("date",new Date())
                ));

        col.insertMany(java.util.List.of(acdc, aerosmith, daftPunk));
    }

    @Test
    void should_list_users_with_pagination() {
        RestAssured.given()
                .get(baseUrl + "?page=0&size=2")
                .then().statusCode(200)
                .body("size()", Matchers.equalTo(2));
    }
    @Test
    void should_list_empty_list_users_with_pagination() {
        RestAssured.given()
                .get(baseUrl + "?page=110&size=2")
                .then().statusCode(200)
                .body("size()", Matchers.equalTo(0));
    }
    @Test
    void should_list_user_logins() {
        RestAssured.given()
                .get(baseUrl + "/logins?page=0&size=5")
                .then().statusCode(200)
                .body("size()", Matchers.equalTo(3))
                .body("[0].login", Matchers.notNullValue());
    }

    @Test
    void should_list_users_by_prefix() {
        RestAssured.given()
                .get(baseUrl + "/prefix?prefix=a&page=0&size=5")
                .then().statusCode(200)
                .body("size()", Matchers.equalTo(2))
                .body("[0].login", Matchers.anyOf(Matchers.is("AC/DC"), Matchers.is("Aerosmith")));
    }

    @Test
    void should_list_empty_list_users_by_prefix() {
        RestAssured.given()
                .get(baseUrl + "/prefix?prefix=asadasdsasvsdvdsvsd&page=0&size=5")
                .then().statusCode(200)
                .body("size()", Matchers.equalTo(0));
    }

    @Test
    void should_list_full_users_by_prefix() {
        RestAssured.given()
                .get(baseUrl + "/prefix/full?prefix=a&page=0&size=5")
                .then().statusCode(200)
                .body("size()", Matchers.equalTo(2))
                .body("[0].login", Matchers.anyOf(Matchers.is("AC/DC"), Matchers.is("Aerosmith")))
                .body("[0].name", Matchers.anyOf(Matchers.is("AC/DC"), Matchers.is("Aerosmith")));
    }

    @Test
    void should_add_user_and_get_by_id() {
        String id =
                RestAssured.given()
                        .contentType(ContentType.JSON)
                        .body(Map.of(
                                "name", "Jan",
                                "surname", "Nowak",
                                "login", "janek",
                                "email", "jan@x.pl",
                                "numerTelefonu", "123"
                        ))
                        .post(baseUrl)
                        .then().statusCode(201)
                        .extract().asString();

        RestAssured.given()
                .get(baseUrl + "/" + id)
                .then().statusCode(200)
                .body("login", Matchers.equalTo("janek"));
    }

    @Test
    void should_put_user_and_get_by_id() {
        String id =  RestAssured.given()
                .get(baseUrl + "/prefix/full?prefix=d&page=0&size=5")
                .then().statusCode(200)
                .body("size()", Matchers.equalTo(1))
                .extract().path("[0].id");
        System.out.println(id);

                RestAssured.given()
                        .contentType(ContentType.JSON)
                        .body(Map.of(
                                "name", "Jan",
                                "surname", "Nowak",
                                "login", "janek",
                                "email", "jan@x.pl",
                                "numerTelefonu", "123"
                        ))
                        .put(baseUrl+"/"+id)
                        .then().statusCode(200);

        RestAssured.given()
                .get(baseUrl + "/" + id)
                .then().statusCode(200)
                .body("login", Matchers.equalTo("janek"));
    }

    @Test
    void should_delete_user_and_get_by_id() {
        String id =  RestAssured.given()
                .get(baseUrl + "/prefix/full?prefix=d&page=0&size=5")
                .then().statusCode(200)
                .body("size()", Matchers.equalTo(1))
                .extract().path("[0].id");
        System.out.println(id);

        RestAssured.given()
                .delete(baseUrl+"/"+id)
                .then().statusCode(200);

        RestAssured.given()
                .get(baseUrl + "/" + id)
                .then().statusCode(404)
                .body("error",Matchers.equalTo("user not found"));
    }
///
    /// sprawnosci
///
    @Test
    void should_add_sprawnosc_and_get_by_id() {
        String id =  RestAssured.given()
                .get(baseUrl + "/prefix/full?prefix=ae&page=0&size=5")
                .then().statusCode(200)
                .body("[0].sprawnosci.size()", Matchers.equalTo(0))
                .extract().path("[0].id");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "source_id", 1,
                        "sprawnosc_type", "bieg",
                        "sprawnosc_name", "100m"
                ))
                .post(baseUrl + "/sprawnosc/" + id)
                .then().statusCode(200)
                .body(Matchers.equalTo("sprawnosc added"));

        RestAssured.given()
                .get(baseUrl + "/" + id)
                .then().statusCode(200)
                .body("sprawnosci.size()", Matchers.equalTo(1))
                .body("sprawnosci[0].sprawnosc_type", Matchers.equalTo("bieg"));
    }
    @Test
    void should_update_sprawnosc_and_get_by_id() {
        String id =  RestAssured.given()
                .get(baseUrl + "/prefix/full?prefix=ac&page=0&size=5")
                .then().statusCode(200)
                .body("[0].sprawnosci.size()", Matchers.equalTo(1))
                .body("[0].sprawnosci[0].source_id",Matchers.equalTo(1))
                .body("[0].sprawnosci[0].sprawnosc_name", Matchers.not(Matchers.equalTo("cat")))
                .extract().path("[0].id");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "source_id", 1,
                        "sprawnosc_type", "bieg",
                        "sprawnosc_name", "cat"
                ))
                .put(baseUrl + "/sprawnosc/" + id)
                .then().statusCode(200)
                .body(Matchers.equalTo("sprawnosc updated"));

        RestAssured.given()
                .get(baseUrl + "/" + id)
                .then().statusCode(200)
                .body("sprawnosci[0].sprawnosc_name", Matchers.equalTo("cat"));

    }
    @Test
    void should_delete_sprawnosc_and_get_by_id() {
        String id =  RestAssured.given()
                .get(baseUrl + "/prefix/full?prefix=ac&page=0&size=5")
                .then().statusCode(200)
                .body("[0].sprawnosci.size()", Matchers.equalTo(1))
                .extract().path("[0].id");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .delete(baseUrl + "/sprawnosc?source_id=1&id=" + id)
                .then().statusCode(200)
                .body(Matchers.equalTo("sprawnosc deleted"));

        RestAssured.given()
                .get(baseUrl + "/" + id)
                .then().statusCode(200)
                .body("sprawnosci.size()", Matchers.equalTo(0));
    }

    ///
    /// paymwnts
    ///
    @Test
    void should_add_payment_and_get_by_id() {
        String id =  RestAssured.given()
                .get(baseUrl + "/prefix/full?prefix=ae&page=0&size=5")
                .then().statusCode(200)
                .body("[0].payments.size()", Matchers.equalTo(0))
                .extract().path("[0].id");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "source_id", 1,
                        "nazwa", "abonament",
                        "date", "2024-11-10",
                        "quantity", 20.0
                ))
                .post(baseUrl + "/payment/" + id)
                .then().statusCode(200)
                .body(Matchers.equalTo("payment added"));

        RestAssured.given()
                .get(baseUrl + "/" + id)
                .then().statusCode(200)
                .body("payments.size()", Matchers.equalTo(1))
                .body("payments[0].nazwa", Matchers.equalTo("abonament"));
    }
    @Test
    void should_update_payment_and_get_by_id() {
        String id =  RestAssured.given()
                .get(baseUrl + "/prefix/full?prefix=ac&page=0&size=5")
                .then().statusCode(200)
                .body("[0].payments.size()", Matchers.equalTo(1))
                .body("[0].payments[0].source_id",Matchers.equalTo(1))
                .body("[0].payments[0].nazwa", Matchers.not(Matchers.equalTo("cat")))
                .extract().path("[0].id");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "source_id", 1,
                        "nazwa", "cat",
                        "date", "2024-11-10",
                        "quantity", 20.0
                ))
                .put(baseUrl + "/payment/" + id)
                .then().statusCode(200)
                .body(Matchers.equalTo("payment updated"));

        RestAssured.given()
                .get(baseUrl + "/" + id)
                .then().statusCode(200)
                .body("payments[0].nazwa", Matchers.equalTo("cat"));

    }
    @Test
    void should_delete_payment_and_get_by_id() {
        String id =  RestAssured.given()
                .get(baseUrl + "/prefix/full?prefix=ac&page=0&size=5")
                .then().statusCode(200)
                .body("[0].payments.size()", Matchers.equalTo(1))
                .extract().path("[0].id");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .delete(baseUrl + "/payment?source_id=1&id=" + id)
                .then().statusCode(200)
                .body(Matchers.equalTo("payment deleted"));

        RestAssured.given()
                .get(baseUrl + "/" + id)
                .then().statusCode(200)
                .body("payments.size()", Matchers.equalTo(0));
    }

    //obsluga bledow

    @Test
    void should_return_404_during_get_when_post_not_found() {
        RestAssured.given()
                .get(baseUrl + "/nonexistent")
                .then().statusCode(404);
    }


    @Test
    void should_return_404_during_put_when_post_not_found() {
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "name", "Jan",
                        "surname", "Nowak",
                        "login", "janek",
                        "email", "jan@x.pl",
                        "numerTelefonu", "123"
                ))
                .put(baseUrl+"/nonexistent")
                .then().statusCode(404);
    }

    @Test
    void should_return_404_during_delete_when_post_not_found() {
        RestAssured.given()
                .contentType(ContentType.JSON)

                .delete(baseUrl+"/nonexistent")
                .then().statusCode(404)
                .body(Matchers.equalTo("not found"));
    }

    @Test
    void should_return_404_during_add_sprawnosc_when_post_not_found() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "source_id", 1,
                        "sprawnosc_type", "bieg",
                        "sprawnosc_name", "100m"
                ))
                .post(baseUrl + "/sprawnosc/nonexist" )
                .then().statusCode(404)
                .body(Matchers.equalTo("user not Found"));

    }

    @Test
    void should_return_400_during_add_sprawnosc_when_duplicate_id() {
        String id =  RestAssured.given()
                .get(baseUrl + "/prefix/full?prefix=ac&page=0&size=5")
                .then().statusCode(200)
                .body("[0].sprawnosci.size()", Matchers.equalTo(1))
                .extract().path("[0].id");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "source_id", 1,
                        "sprawnosc_type", "bieg",
                        "sprawnosc_name", "100m"
                ))
                .post(baseUrl + "/sprawnosc/" + id)
                .then().statusCode(400)
                .body(Matchers.equalTo("source_id must be unique"));

    }

    @Test
    void should_return_404_during_put_sprawnosc_when_user_not_found() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "source_id", 1,
                        "sprawnosc_type", "bieg",
                        "sprawnosc_name", "cat"
                ))
                .put(baseUrl + "/sprawnosc/noteist")
                .then().statusCode(404)
                .body(Matchers.equalTo("user not Found"));



    }
    @Test
    void should_return_404_during_put_sprawnosc_when_sprawnosc_not_found() {
        String id =  RestAssured.given()
                .get(baseUrl + "/prefix/full?prefix=ac&page=0&size=5")
                .then().statusCode(200)
                .body("[0].sprawnosci.size()", Matchers.equalTo(1))
                .body("[0].sprawnosci[0].source_id",Matchers.equalTo(1))
                .body("[0].sprawnosci[0].sprawnosc_name", Matchers.not(Matchers.equalTo("cat")))
                .extract().path("[0].id");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "source_id", 312,
                        "sprawnosc_type", "bieg",
                        "sprawnosc_name", "cat"
                ))
                .put(baseUrl + "/sprawnosc/" + id)
                .then().statusCode(404)
                .body(Matchers.equalTo("sprawnosc not found"));


    }
    @Test
    void should_return_404_during_delete_sprawnosc_when_user_not_found() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .delete(baseUrl + "/sprawnosc?source_id=1&id=notexist")
                .then().statusCode(404)
                .body(Matchers.equalTo("user not Found"));

    }
    @Test
    void should_return_404_during_delete_sprawnosc_when_sprawnosc_not_found() {
        String id =  RestAssured.given()
                .get(baseUrl + "/prefix/full?prefix=ac&page=0&size=5")
                .then().statusCode(200)
                .body("[0].sprawnosci.size()", Matchers.equalTo(1))
                .extract().path("[0].id");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .delete(baseUrl + "/sprawnosc?source_id=121&id=" + id)
                .then().statusCode(404)
                .body(Matchers.equalTo("sprawnosc not found"));

    }


    @Test
    void should_return_404_during_add_payment_when_post_not_found() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "source_id", 1,
                        "nazwa", "abonament",
                        "date", "2024-11-10",
                        "quantity", 20.0
                ))
                .post(baseUrl + "/payment/nonexist" )
                .then().statusCode(404)
                .body(Matchers.equalTo("user not Found"));

    }

    @Test
    void should_return_400_during_add_payment_when_duplicate_id() {
        String id =  RestAssured.given()
                .get(baseUrl + "/prefix/full?prefix=ac&page=0&size=5")
                .then().statusCode(200)
                .body("[0].payments.size()", Matchers.equalTo(1))
                .extract().path("[0].id");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "source_id", 1,
                        "nazwa", "abonament",
                        "date", "2024-11-10",
                        "quantity", 20.0
                ))
                .post(baseUrl + "/payment/" + id)
                .then().statusCode(400)
                .body(Matchers.equalTo("source_id must be unique"));

    }

    @Test
    void should_return_404_during_put_payment_when_user_not_found() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "source_id", 1,
                        "nazwa", "abonament",
                        "date", "2024-11-10",
                        "quantity", 20.0
                ))
                .put(baseUrl + "/payment/noteist")
                .then().statusCode(404)
                .body(Matchers.equalTo("user not Found"));



    }
    @Test
    void should_return_404_during_put_payment_when_payment_not_found() {
        String id =  RestAssured.given()
                .get(baseUrl + "/prefix/full?prefix=ac&page=0&size=5")
                .then().statusCode(200)
                .body("[0].payments.size()", Matchers.equalTo(1))
                .body("[0].payments[0].source_id",Matchers.equalTo(1))
                .extract().path("[0].id");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "source_id", 1231,
                        "nazwa", "abonament",
                        "date", "2024-11-10",
                        "quantity", 20.0
                ))
                .put(baseUrl + "/payment/" + id)
                .then().statusCode(404)
                .body(Matchers.equalTo("payment not found"));


    }
    @Test
    void should_return_404_during_delete_payment_when_user_not_found() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .delete(baseUrl + "/payment?source_id=1&id=notexist")
                .then().statusCode(404)
                .body(Matchers.equalTo("user not Found"));

    }
    @Test
    void should_return_404_during_delete_payment_when_payment_not_found() {
        String id =  RestAssured.given()
                .get(baseUrl + "/prefix/full?prefix=ac&page=0&size=5")
                .then().statusCode(200)
                .body("[0].payments.size()", Matchers.equalTo(1))
                .extract().path("[0].id");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .delete(baseUrl + "/payment?source_id=121&id=" + id)
                .then().statusCode(404)
                .body(Matchers.equalTo("payment not found"));

    }
}

