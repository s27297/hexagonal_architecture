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
class PostsTest {
    static MongoDBContainer mongo = new MongoDBContainer("mongo:7");
    String baseUrl = "http://localhost:8080/posts";
    @DynamicPropertySource
    static void mongoProps(DynamicPropertyRegistry r) {
        mongo.start();
        r.add("spring.data.mongodb.uri", mongo::getReplicaSetUrl);
    }
    @Autowired MongoTemplate mongoTemplate;


    @BeforeEach
    void seed() {
        mongoTemplate.getDb().drop();

        var col = mongoTemplate.getDb().getCollection("posts");

        // AC/DC z jednym albumem i jednym utworem
        var acdc = new org.bson.Document()
                .append("nazwa", "AC/DC")
                .append("opis", "AC/DC")
                .append("date_of_creation", new Date())
                .append("images", java.util.List.of())
                .append("likes", java.util.List.of())
                .append("comments", java.util.List.of(
                        new org.bson.Document()
                                .append("source_id", 1)
                                .append("user_id", "123213232dvsd32e")
                                .append("text", "dsfsdfsfsdfd")
                                .append("images", java.util.List.of(
                                        new org.bson.Document()
                                                .append("source_id", 101)
                                                .append("nazwa", "MPEG")
                                                .append("url", "http://cat.mpeg")
                                ))
                                .append("reply",null)
                ));

        var aerosmith = new org.bson.Document()
                .append("nazwa", "Aerosmith")
                .append("opis", "Aerosmith")
                .append("date_of_creation", new Date())
                .append("images", java.util.List.of())
                .append("likes", java.util.List.of(
                        new org.bson.Document()
                                .append("source_id", 1)
                                .append("user_id", "123213232dvsd32e")
                                .append("value", 3)
                ))
                .append("comments", java.util.List.of());

        var daftPunk = new org.bson.Document()
                .append("nazwa", "Daft Punk")
                .append("opis", "Daft Punk")
                .append("date_of_creation", new Date())
                .append("images", java.util.List.of(
                                new org.bson.Document()
                                        .append("source_id", 1)
                                        .append("nazwa", "123213232dvsd32e")
                                        .append("url", "http://cat.mpeg")

                ))
                .append("likes", java.util.List.of())
                .append("comments", java.util.List.of());


        col.insertMany(java.util.List.of(acdc, aerosmith, daftPunk));
    }


    @Test
    void should_return_empty_list_when_prefix_not_found(){
        RestAssured.given()
                .get(baseUrl + "/nazwa/adfsfsdfs?page=0&size=2")
                .then().statusCode(200)
                .body("size()", Matchers.equalTo(0));
    }
    @Test void should_return_empty_list_when_prefix_full_not_found() {
         RestAssured.given()
                .get(baseUrl + "/nazwa/full/aasdasd?page=0&size=2")
                .then().statusCode(200)
                .body("size()", Matchers.equalTo(0));
    }
    @Test
    void should_list_posts_with_pagination_and_filter_then_get_po_id() {
       String id= RestAssured.given()
                .get(baseUrl+"/nazwa/a?page=0&size=2")
                .then().statusCode(200)
                .body("size()", Matchers.equalTo(2))
                .body("[0].nazwa", Matchers.anyOf(Matchers.is("AC/DC"), Matchers.is("Aerosmith")))
                .extract().path("[0].id");
        System.out.println(id);
        RestAssured.given()
                .get(baseUrl+"/"+id)
                .then().statusCode(200)
                .body("nazwa",  Matchers.anyOf(Matchers.is("AC/DC"), Matchers.is("Aerosmith")));
    }
    @Test
    void should_list_posts_with_pagination_and_filter_then_get_po_id2() {
      String id=  RestAssured.given()
                .get(baseUrl+"/nazwa/full/d?page=0&size=2")
                .then().statusCode(200)
                .body("size()", Matchers.equalTo(1))
                .body("[0].nazwa", Matchers.equalTo("Daft Punk"))
              .extract().path("[0].id");
        System.out.println(id);
        RestAssured.given()
                .get(baseUrl+"/full/"+id)
                .then().statusCode(200)
                .body("nazwa", Matchers.equalTo("Daft Punk"));
    }
    @Test
    void should_list_posts_with_pagination() {
        RestAssured.given()
                .get(baseUrl+"?page=1&size=2")
                .then().statusCode(200)
                .body("size()", Matchers.equalTo(1));
    }

    @Test
    void should_add_post_and_get_it_by_id() {
      String id=  RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("nazwa", "Queen","opis","opis"))
                .post(baseUrl)
                .then().statusCode(201)
                .extract().asString();
        System.out.println(id);
        RestAssured.given()
                .get(baseUrl+"/full/"+id)
                .then().statusCode(200)
                .body("nazwa", Matchers.equalTo("Queen"))
                .body("opis", Matchers.equalTo("opis"));

    }
    @Test
    void should_add_post_and__and_get_it_by_id() {
        String id=  RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("nazwa", "Queen","opis","opis"))
                .post(baseUrl)
                .then().statusCode(201)
                .extract().asString();

         RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("nazwa", "crown","opis","qww"))
                .put(baseUrl+"/"+id)
                .then().statusCode(200)
                .extract().asString();

        RestAssured.given()
                .get(baseUrl+"/full/"+id)
                .then().statusCode(200)
                .body("nazwa", Matchers.equalTo("crown"))
                .body("opis", Matchers.equalTo("qww"));

    }

    @Test
    void should_add_post_and_delete_and_get_it_by_id() {
        String id=  RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("nazwa", "Queen","opis","opis"))
                .post(baseUrl)
                .then().statusCode(201)
                .extract().asString();
        RestAssured.given()
                .delete(baseUrl+"/"+id)
                .then().statusCode(200)
                .extract().asString();
        RestAssured.given()
                .get(baseUrl + "/"+id)
                .then().statusCode(404);
    }
    /// ////////////////////////////////////////
    // images
// ///////////////////////////////////
    @Test
    void should_add_second_image_to_post_then_get_po_id() {
        String id=  RestAssured.given()
                .get(baseUrl+"/nazwa/full/d?page=0&size=2")
                .then().statusCode(200)
                .body("images.size()", Matchers.equalTo(1))
                .extract().path("[0].id");
        System.out.println(id);
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("nazwa", "Queen","url","hrttp://ewrewr"))
                .post(baseUrl+"/image/"+id)
                .then().statusCode(200)
                .body(Matchers.equalTo("Image added with source_id 2"));

        RestAssured.given()
                .get(baseUrl+"/full/"+id)
                .then().statusCode(200)
                .body("images.size()",  Matchers.equalTo(2));
    }

    @Test
    void should_add_first_image_to_post_then_get_po_id() {
        String id=  RestAssured.given()
                .get(baseUrl+"/nazwa/full/a?page=0&size=2")
                .then().statusCode(200)
                .body("[0].images.size()", Matchers.equalTo(0))
                .extract().path("[0].id");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("nazwa", "Queen","url","hrttp://ewrewr"))
                .post(baseUrl+"/image/"+id)
                .then().statusCode(200)
                .body(Matchers.equalTo("Image added with source_id 1"));

        RestAssured.given()
                .get(baseUrl+"/full/"+id)
                .then().statusCode(200)
                .body("images.size()",  Matchers.equalTo(1))
                .body("images[0].nazwa", Matchers.equalTo("Queen"))
                .body("images[0].url", Matchers.equalTo("hrttp://ewrewr"));
    }

    @Test
    void should_update_first_image_in_post_then_get_po_id() {
        String id=  RestAssured.given()
                .get(baseUrl+"/nazwa/full/d?page=0&size=2")
                .then().statusCode(200)
                .body("images.size()", Matchers.equalTo(1))
                .body("images[0].nazwa", Matchers.not(Matchers.equalTo("Q")))
                .body("images[0].url", Matchers.not(Matchers.equalTo("hrttp://ewrewr")))
                .extract().path("[0].id");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("source_id",1,"nazwa", "Q","url","hrttp://ewrewr"))
                .put(baseUrl+"/image/"+id)
                .then().statusCode(200)
                .body(Matchers.equalTo("image was updated"));

        RestAssured.given()
                .get(baseUrl+"/full/"+id)
                .then().statusCode(200)
                .body("images.size()",  Matchers.equalTo(1))
                .body("images[0].nazwa", Matchers.equalTo("Q"))
                .body("images[0].url", Matchers.equalTo("hrttp://ewrewr"));
    }
    @Test
    void should_delete_first_image_in_post_then_get_po_id() {
        String id=  RestAssured.given()
                .get(baseUrl+"/nazwa/full/d?page=0&size=2")
                .then().statusCode(200)
                .body("images.size()", Matchers.equalTo(1))
                .extract().path("[0].id");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("source_id",1,"id", id))
                .delete(baseUrl+"/image")
                .then().statusCode(200)
                .body(Matchers.equalTo("image was deleted"));

        RestAssured.given()
                .get(baseUrl+"/full/"+id)
                .then().statusCode(200)
                .body("images.size()",  Matchers.equalTo(0));
    }
/// ////
/// comments
//////
@Test
void should_add_second_comment_to_post_then_get_po_id() {
    String id=  RestAssured.given()
            .get(baseUrl+"/nazwa/full/ac?page=0&size=2")
            .then().statusCode(200)
            .body("[0].comments.size()", Matchers.equalTo(1))
            .extract().path("[0].id");
    System.out.println(id);
    RestAssured.given()
            .contentType(ContentType.JSON)
            .body(Map.of("user_id", "k2","text","comment2","reply","1"))
            .post(baseUrl+"/comment/"+id)
            .then().statusCode(200)
            .body(Matchers.equalTo("Comment added with source_id 2"));

    RestAssured.given()
            .get(baseUrl+"/full/"+id)
            .then().statusCode(200)
            .body("comments.size()",  Matchers.equalTo(2));
}

    @Test
    void should_add_first_comment_to_post_then_get_po_id() {
        String id=  RestAssured.given()
                .get(baseUrl+"/nazwa/full/ae?page=0&size=2")
                .then().statusCode(200)
                .body("[0].comments.size()", Matchers.equalTo(0))
                .extract().path("[0].id");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("user_id", "k2","text","comment2","reply","1"))
                .post(baseUrl+"/comment/"+id)
                .then().statusCode(200)
                .body(Matchers.equalTo("Comment added with source_id 1"));

        RestAssured.given()
                .get(baseUrl+"/full/"+id)
                .then().statusCode(200)
                .body("comments.size()",  Matchers.equalTo(1))
                .body("comments[0].user_id", Matchers.equalTo("k2"))
                .body("comments[0].text", Matchers.equalTo("comment2"))
                .body("comments[0].reply", Matchers.equalTo("1"));
    }

    @Test
    void should_update_first_comment_in_post_then_get_po_id() {
        String id=  RestAssured.given()
                .get(baseUrl+"/nazwa/full/ac?page=0&size=2")
                .then().statusCode(200)
                .body("images.size()", Matchers.equalTo(1))
                .body("comments[0].user_id", Matchers.not(Matchers.equalTo("k2")))
                .body("comments[0].text", Matchers.not(Matchers.equalTo("comment2")))
                .body("comments[0].reply", Matchers.not(Matchers.equalTo("1")))
                .extract().path("[0].id");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("source_id",1,"user_id", "k2","text","comment2","reply","1"))
                .put(baseUrl+"/comment/"+id)
                .then().statusCode(200)
                .body(Matchers.equalTo("comment was updated"));

        RestAssured.given()
                .get(baseUrl+"/full/"+id)
                .then().statusCode(200)
                .body("comments.size()",  Matchers.equalTo(1))
                .body("comments[0].user_id", Matchers.equalTo("k2"))
                .body("comments[0].text", Matchers.equalTo("comment2"))
                .body("comments[0].reply", Matchers.equalTo("1"));
    }
    @Test
    void should_delete_first_comment_in_post_then_get_po_id() {
        String id=  RestAssured.given()
                .get(baseUrl+"/nazwa/full/ac?page=0&size=2")
                .then().statusCode(200)
                .body("comments.size()", Matchers.equalTo(1))
                .extract().path("[0].id");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("source_id",1,"id", id))
                .delete(baseUrl+"/comment")
                .then().statusCode(200)
                .body(Matchers.equalTo("comment was deleted"));

        RestAssured.given()
                .get(baseUrl+"/full/"+id)
                .then().statusCode(200)
                .body("comments.size()",  Matchers.equalTo(0));
    }
/// /////
/// //////////////image to comment
/// ////////

    @Test
    void should_add_one_hundred_second_image_to_comment_then_get_post_po_id() {
    String id=  RestAssured.given()
            .get(baseUrl+"/nazwa/full/ac?page=0&size=2")
            .then().statusCode(200)
            .body("[0].comments[0].images.size()", Matchers.equalTo(1))
            .extract().path("[0].id");
    RestAssured.given()
            .contentType(ContentType.JSON)
            .body(Map.of("comment_id",1,"nazwa", "Q","url","hrttp://ewrewr"))
            .post(baseUrl+"/comment/image/"+id)
            .then().statusCode(200)
            .body(Matchers.equalTo("Image added with source_id 102"));

    RestAssured.given()
            .get(baseUrl+"/full/"+id)
            .then().statusCode(200)
            .body("comments[0].images.size()",  Matchers.equalTo(2))
            .body("comments[0].images[1].nazwa", Matchers.equalTo("Q"))
            .body("comments[0].images[1].url", Matchers.equalTo("hrttp://ewrewr"))
    ;
}

    @Test
    void should_update_first_image_in_comment_then_get_post_po_id() {
        String id=  RestAssured.given()
                .get(baseUrl+"/nazwa/full/ac?page=0&size=2")
                .then().statusCode(200)
                .body("comments.images.size()", Matchers.equalTo(1))
                .body("comments[0].images.size()", Matchers.equalTo(1))
                .body("comments[0].images[0].nazwa", Matchers.not(Matchers.equalTo("Q")))
                .body("comments[0].images[0].source_id", Matchers.not(Matchers.equalTo(101)))
                .body("comments[0].images[0].url", Matchers.not(Matchers.equalTo("hrttp://ewrewr")))
                .extract().path("[0].id");

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("comment_id",1,"source_id",101,"nazwa", "Q","url","hrttp://ewrewr"))
                .put(baseUrl+"/comment/image/"+id)
                .then().statusCode(200)
                .body(Matchers.equalTo("image was updated"));

        RestAssured.given()
                .get(baseUrl+"/full/"+id)
                .then().statusCode(200)
                .body("comments[0].images.size()",  Matchers.equalTo(1))
                .body("comments[0].images[0].nazwa", Matchers.equalTo("Q"))
                .body("comments[0].images[0].url", Matchers.equalTo("hrttp://ewrewr"));
    }

    @Test
    void should_delete_first_image_in_comment_then_get_post_po_id() {
        String id=  RestAssured.given()
                .get(baseUrl+"/nazwa/full/ac?page=0&size=2")
                .then().statusCode(200)
                .body("comments[0].images.size()", Matchers.equalTo(1))
                .extract().path("[0].id");

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("comment_id",1,"source_id",101,"id", id))
                .delete(baseUrl+"/comment/image")
                .then().statusCode(200)
                .body(Matchers.equalTo("image was deleted"));

        RestAssured.given()
                .get(baseUrl+"/full/"+id)
                .then().statusCode(200)
                .body("comments[0].images.size()",  Matchers.equalTo(0));
    }

/// /////////
/// likes
/// /////

    @Test
    void should_add_like_to_post_then_get_po_id() {
    String id=  RestAssured.given()
            .get(baseUrl+"/nazwa/full/aeros?page=0&size=2")
            .then().statusCode(200)
            .body("[0].likes.size()", Matchers.equalTo(1))
            .extract().path("[0].id");

    RestAssured.given()
            .contentType(ContentType.JSON)
            .body(Map.of("user_id", "k2","value",1))
            .put(baseUrl+"/likes/"+id)
            .then().statusCode(200)
            .body(Matchers.equalTo("like was added with source id 2"));

    RestAssured.given()
            .get(baseUrl+"/full/"+id)
            .then().statusCode(200)
            .body("likes.size()",  Matchers.equalTo(2));
}

    @Test
    void should_add_like_and_delete_it_to_post_then_get_po_id() {
        String id=  RestAssured.given()
                .get(baseUrl+"/nazwa/full/aeros?page=0&size=2")
                .then().statusCode(200)
                .body("[0].likes.size()", Matchers.equalTo(1))
                .extract().path("[0].id");

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("user_id", "k2","value",1))
                .put(baseUrl+"/likes/"+id)
                .then().statusCode(200)
                .body(Matchers.equalTo("like was added with source id 2"));

        RestAssured.given()
                .get(baseUrl+"/full/"+id)
                .then().statusCode(200)
                .body("likes.size()",  Matchers.equalTo(2));

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("user_id", "k2","value",0))
                .put(baseUrl+"/likes/"+id)
                .then().statusCode(200)
                .body(Matchers.equalTo("like was deleted"));

        RestAssured.given()
                .get(baseUrl+"/full/"+id)
                .then().statusCode(200)
                .body("likes.size()",  Matchers.equalTo(1));
    }

    @Test
    void should_update_like_to_post_then_get_po_id() {
        String id=  RestAssured.given()
                .get(baseUrl+"/nazwa/full/aeros?page=0&size=2")
                .then().statusCode(200)
                .body("[0].likes.size()", Matchers.equalTo(1))
                .body("[0].likes[0].value", Matchers.equalTo(3))
                .extract().path("[0].id");

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("user_id", "123213232dvsd32e","value",1))
                .put(baseUrl+"/likes/"+id)
                .then().statusCode(200)
                .body(Matchers.equalTo("like was changed"));

        RestAssured.given()
                .get(baseUrl+"/full/"+id)
                .then().statusCode(200)
                .body("likes.size()",  Matchers.equalTo(1))
                .body("likes[0].value", Matchers.equalTo(1))
        ;
    }


    //    sprawdzenia codu 404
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
                .body(Map.of("nazwa", "crown","opis","qww"))
                .put(baseUrl+"/noneexistent")
                .then().statusCode(404);

    }
    @Test
    void should_return_404_during_delete_when_post_not_found() {
        RestAssured.given()
                .delete(baseUrl + "/nonexistent")
                .then().statusCode(404)
                .body(Matchers.equalTo("not found"));
    }


    @Test
    void should_return_404_during_add_image_when_post_not_found() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("nazwa", "Queen","url","hrttp://ewrewr"))
                .post(baseUrl+"/image/notexist")
                .then().statusCode(404)
                .body(Matchers.equalTo("post not found"));

    }


    @Test
    void should_return_404_during_put_image_when_post_not_found() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("source_id",1,"nazwa", "Q","url","hrttp://ewrewr"))
                .put(baseUrl+"/image/notexist")
                .then().statusCode(404)
                .body(Matchers.equalTo("post not found"));
    }


    @Test
    void should_return_404_during_put_image_when_image_not_found() {
        String id=  RestAssured.given()
                .get(baseUrl+"/nazwa/full/d?page=0&size=2")
                .then().statusCode(200)
                .body("[0].images.size()", Matchers.equalTo(1))
                .body("[0].images[0].source_id",Matchers.equalTo(1))
                .extract().path("[0].id");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("source_id",2,"nazwa", "Q","url","hrttp://ewrewr"))
                .put(baseUrl+"/image/"+id)
                .then().statusCode(404)
                .body(Matchers.equalTo("image not found"));
    }

    @Test
    void should_return_404_during_delete_image_when_post_not_found() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("source_id",1,"id","notexist"))
                .delete(baseUrl+"/image")
                .then().statusCode(404)
                .body(Matchers.equalTo("post not found"));
    }

    @Test
    void should_return_404_during_delete_image_when_image_not_found() {
        String id=  RestAssured.given()
                .get(baseUrl+"/nazwa/full/d?page=0&size=2")
                .then().statusCode(200)
                .body("[0].images.size()", Matchers.equalTo(1))
                .body("[0].images[0].source_id",Matchers.equalTo(1))
                .extract().path("[0].id");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("source_id",342,"id", id))
                .delete(baseUrl+"/image")
                .then().statusCode(404)
                .body(Matchers.equalTo("image not found"));

    }
/// ///////
    //    /// comments
//    ///
    @Test
    void should_return_404_during_add_comment_when_post_not_found() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("user_id", "k2","text","comment2","reply","1"))
                .post(baseUrl+"/comment/notexist")
                .then().statusCode(404)
                .body(Matchers.equalTo("post not found"));

    }

    @Test
    void should_return_404_during_put_comment_when_post_not_found() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("source_id",1,"user_id", "k2","text","comment2","reply","1"))
                .put(baseUrl+"/comment/notexist")
                .then().statusCode(404)
                .body(Matchers.equalTo("post not found"));

    }

    @Test
    void should_return_404_during_put_comment_when_comment_not_found() {
        String id=  RestAssured.given()
                .get(baseUrl+"/nazwa/full/ac?page=0&size=2")
                .then().statusCode(200)
                .body("images.size()", Matchers.equalTo(1))
                .extract().path("[0].id");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("source_id",10,"user_id", "k2","text","comment2","reply","1"))
                .put(baseUrl+"/comment/"+id)
                .then().statusCode(404)
                .body(Matchers.equalTo("comment not found"));

    }

    @Test
    void should_return_404_during_delete_comment_when_post_not_found() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("source_id",1,"id", "notexist"))
                .delete(baseUrl+"/comment")
                .then().statusCode(404)
                .body(Matchers.equalTo("post not found"));

    }

    @Test
    void should_return_404_during_delete_comment_when_comment_not_found() {
        String id=  RestAssured.given()
                .get(baseUrl+"/nazwa/full/ac?page=0&size=2")
                .then().statusCode(200)
                .body("comments.size()", Matchers.equalTo(1))
                .extract().path("[0].id");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("source_id",10,"id", id))
                .delete(baseUrl+"/comment")
                .then().statusCode(404)
                .body(Matchers.equalTo("comment not found"));

    }
/// //////
//    /// //////////////image to comment
//    ///
    @Test
    void should_return_404_during_add_image_to_comment_when_post_not_found() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("comment_id",1,"nazwa", "Q","url","hrttp://ewrewr"))
                .post(baseUrl+"/comment/image/notexist")
                .then().statusCode(404)
                .body(Matchers.equalTo("post not found"));

        ;
    }

    @Test
    void should_return_404_during_add_image_to_comment_when_comment_not_found() {
        String id=  RestAssured.given()
                .get(baseUrl+"/nazwa/full/ac?page=0&size=2")
                .then().statusCode(200)
                .body("[0].comments.images.size()", Matchers.equalTo(1))
                .extract().path("[0].id");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("comment_id",10000,"nazwa", "Q","url","hrttp://ewrewr"))
                .post(baseUrl+"/comment/image/"+id)
                .then().statusCode(404)
                .body(Matchers.equalTo("comment not found"));

    }



    @Test
    void should_return_404_during_put_image_to_comment_when_post_not_found() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("comment_id", 1, "source_id", 101, "nazwa", "Q", "url", "hrttp://ewrewr"))
                .put(baseUrl + "/comment/image/notexist")
                .then().statusCode(404)
                .body(Matchers.equalTo("post not found"));
    }


    @Test
    void should_return_404_during_put_image_to_comment_when_comment_not_found() {
        String id=  RestAssured.given()
                .get(baseUrl+"/nazwa/full/ac?page=0&size=2")
                .then().statusCode(200)
                .body("comments.images.size()", Matchers.equalTo(1))
                .body("comments[0].images.size()", Matchers.equalTo(1))
                .extract().path("[0].id");

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("comment_id",1123,"source_id",101,"nazwa", "Q","url","hrttp://ewrewr"))
                .put(baseUrl+"/comment/image/"+id)
                .then().statusCode(404)
                .body(Matchers.equalTo("comment not found"));
    }


    @Test
    void should_return_404_during_put_image_to_comment_when_image_not_found() {
        String id=  RestAssured.given()
                .get(baseUrl+"/nazwa/full/ac?page=0&size=2")
                .then().statusCode(200)
                .body("comments.images.size()", Matchers.equalTo(1))
                .extract().path("[0].id");

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("comment_id",1,"source_id",10234,"nazwa", "Q","url","hrttp://ewrewr"))
                .put(baseUrl+"/comment/image/"+id)
                .then().statusCode(404)
                .body(Matchers.equalTo("image not found"));

    }



    @Test
    void should_return_404_during_delete_image_in_comment_when_post_not_found() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("comment_id",1,"source_id",101,"id", "notexist"))
                .delete(baseUrl+"/comment/image")
                .then().statusCode(404)
                .body(Matchers.equalTo("post not found"));

    }

    @Test
    void should_return_404_during_delete_image_in_comment_when_comment_not_found() {
        String id=  RestAssured.given()
                .get(baseUrl+"/nazwa/full/ac?page=0&size=2")
                .then().statusCode(200)
                .extract().path("[0].id");

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("comment_id",12,"source_id",101,"id", id))
                .delete(baseUrl+"/comment/image")
                .then().statusCode(404)
                .body(Matchers.equalTo("comment not found"));

    }

    @Test
    void should_return_404_during_delete_image_in_comment_when_image_not_found() {
        String id=  RestAssured.given()
                .get(baseUrl+"/nazwa/full/ac?page=0&size=2")
                .then().statusCode(200)
                .extract().path("[0].id");

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("comment_id",1,"source_id",10132,"id", id))
                .delete(baseUrl+"/comment/image")
                .then().statusCode(404)
                .body(Matchers.equalTo("image not found"));

    }

/// /likes
    @Test
    void should_return_404_during_changing_like_when_post_not_found() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("user_id", "k2", "value", 1))
                .put(baseUrl + "/likes/notexist")
                .then().statusCode(404)
                .body(Matchers.equalTo("post not found"));
    }

    @Test
    void should_return_404_during_delete_like_when_user_not_found() {
        String id=  RestAssured.given()
                .get(baseUrl+"/nazwa/full/aeros?page=0&size=2")
                .then().statusCode(200)
                .body("[0].likes.size()", Matchers.equalTo(1))
                .extract().path("[0].id");

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("user_id", "k2","value",0))
                .put(baseUrl+"/likes/"+id)
                .then().statusCode(404)
                .body(Matchers.equalTo("like not found"));

    }


    @Test
    void should_return_400_during_changing_like_when_like_not_in_bound() {
        String id=  RestAssured.given()
                .get(baseUrl+"/nazwa/full/aeros?page=0&size=2")
                .then().statusCode(200)
                .body("[0].likes.size()", Matchers.equalTo(1))
                .extract().path("[0].id");

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(Map.of("user_id", "k2", "value", -1))
                .put(baseUrl + "/likes/"+id)
                .then().statusCode(400)
                .body(Matchers.equalTo("like value must be between 0 and 5"));
    }
}
