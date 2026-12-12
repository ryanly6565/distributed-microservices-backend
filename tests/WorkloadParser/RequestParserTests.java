package WorkloadParser;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RequestParserTests {
    private static final int servicePort = 8100;
    private static final String serviceHost = "localhost";
    private static RequestParser parser;

    @BeforeAll
    static void initAll() {
        String serviceLocation = String.format("%s:%d", serviceHost, servicePort);
        parser = new RequestParser(new String[]{serviceLocation});
    }

    @Test
    void emptyCommandReturnsNothing() {
        var line = "";
        var request = parser.parseLine(line);
        assertTrue(request.isEmpty());
    }

    @Test
    void invalidServiceReturnsNothing() {
        var line = "XYZ get 4";
        var request = parser.parseLine(line);
        assertTrue(request.isEmpty());
    }

    //region User Service
    @Test
     void getUserWithoutIdReturnsNothing() {
        var line = "USER get ";
        var request = parser.parseLine(line);
        assertTrue(request.isEmpty());
    }

    @Test
    void getUserWithIdReturnsNonEmptyRequest() {
        var line = "USER GET 123";
        var request = parser.parseLine(line);
        assertTrue(request.isPresent());
        assertEquals("GET", request.get().method());
    }

    @Test
    void getUserWithIdPicksValidLocation() {
        var line = "USER GET 123";
        var request = parser.parseLine(line);
        assertEquals(servicePort, request.get().uri().getPort());
        assertEquals(serviceHost, request.get().uri().getHost());
    }

    @Test
    void getUserWithIdSetsProperPath() {
        var userId = 123;
        var line = String.format("USER get %d", userId);
        var request = parser.parseLine(line);
        assertEquals(String.format("/user/%d", userId), request.get().uri().getPath());
    }

    @Test
    void createUserWithTooFewArgumentsReturnsNothing() {
        var line = "USER create a";
        var request = parser.parseLine(line);
        assertTrue(request.isEmpty());
    }

    @Test
    void createUserWithTooManyArgumentsReturnsNothing() {
        var line = "USER create 1 2 3 4 5";
        var request = parser.parseLine(line);
        assertTrue(request.isEmpty());
    }

    @Test
    void createUserGivenValidArgumentsReturnsPOSTRequest() {
        var line = "USER create 1 myUsername email password";
        var request = parser.parseLine(line);
        assertTrue(request.isPresent());
        assertEquals("POST", request.get().method());
    }

    @Test
    void createUserSetsProperPath() {
        var line = "USER create 1 myUsername email password";
        var request = parser.parseLine(line);
        assertEquals("/user", request.get().uri().getPath());
    }

    @Test
    void updateUserGivenTooManyArgumentsReturnsNothing() {
        var line = "USER update 1 username email password extra";
        var request = parser.parseLine(line);
        assertTrue(request.isEmpty());
    }

    @Test
    void updateUserGivenImproperlyFormattedArgumentsReturnsNothing() {
        var line = "USER update 1 username email password";
        var request = parser.parseLine(line);
        assertTrue(request.isEmpty());
    }

    @Test
    void updateUserGivenValidArgumentsReturnsRequest() {
        var line = "USER update 1 username:newUsername email:newEmail password:newPassword";
        var request = parser.parseLine(line);
        assertTrue(request.isPresent());
        assertEquals("POST", request.get().method().toUpperCase());
    }

    @Test
    void updateUserGivenSingleArgumentReturnsRequest() {
        var line = "USER update 1 username:newUsername";
        var request = parser.parseLine(line);
        assertTrue(request.isPresent());
    }

    @Test
    void updateUserSetsProperPath() {
        var line = "USER update 1 username:newUsername email:newEmail password:newPassword";
        var request = parser.parseLine(line);
        assertTrue(request.isPresent());
        assertEquals("/user", request.get().uri().getPath());
    }

    @Test
    void deleteUserWithoutArgumentsReturnsNothing() {
        var line = "USER delete 1 username";
        var request = parser.parseLine(line);
        assertTrue(request.isEmpty());
    }

    @Test
    void deleteUserGivenAllArgumentsReturnsRequest() {
        var line = "USER delete 1 username email password";
        var request = parser.parseLine(line);
        assertTrue(request.isPresent());
    }

    //endregion
    //region Product Service
    @Test
    void productInfoGivenNoIdReturnsNothing() {
        var line = "PRODUCT info";
        var request = parser.parseLine(line);
        assertTrue(request.isEmpty());
    }

    @Test
    void productInfoGivenIdReturnsGETRequest() {
        var line = "PRODUCT info 4";
        var request = parser.parseLine(line);
        assertTrue(request.isPresent());
        assertEquals("get", request.get().method().toLowerCase());
    }

    @Test
    void productInfoSetsProperPath() {
        var productId = 4;
        var line = "PRODUCT info " + productId;
        var request = parser.parseLine(line);
        assertTrue(request.isPresent());

        var expected = String.format("/product/%d", productId);
        assertEquals(expected, request.get().uri().getPath());
    }

    @Test
    void createProductWithTooManyArgumentsReturnsNothing() {
        var line = "PRODUCT create id name price quantity extra1 extra2";
        var request = parser.parseLine(line);
        assertTrue(request.isEmpty());
    }

    @Test
    void deleteProductWithTooManyArgumentsReturnsNothing() {
        var line = "PRODUCT delete id name price quantity extra";
        var request = parser.parseLine(line);
        assertTrue(request.isEmpty());
    }

    @Test
    void createProductWithTooFewArgumentsReturnsNothing() {
        var line = "PRODUCT create id name price";
        var request = parser.parseLine(line);
        assertTrue(request.isEmpty());
    }

    @Test
    void deleteProductWithMissingArgumentsReturnsNothing() {
        var line = "PRODUCT delete id name price";
        var request = parser.parseLine(line);
        assertTrue(request.isEmpty());
    }

    @Test
    void createProductWithValidArgumentsReturnsPOSTRequest() {
        var line = "PRODUCT create 3 myProduct description 3.99 20";
        var request = parser.parseLine(line);
        assertTrue(request.isPresent());
        assertEquals("POST", request.get().method().toUpperCase());
    }

    @Test
    void createProductWithValidArgumentsSetsPath() {
        var line = "PRODUCT create 3 myProduct description 3.99 20";
        var request = parser.parseLine(line);
        assertTrue(request.isPresent());
        assertEquals("/product", request.get().uri().getPath());
    }

    @Test
    void deleteProductWithValidArgumentsReturnsPOSTRequest() {
        var line = "PRODUCT delete 3 myProduct 3.99 20";
        var request = parser.parseLine(line);
        assertTrue(request.isPresent());
        assertEquals("POST", request.get().method().toUpperCase());
    }

    @Test
    void deleteProductWithValidArgumentsSetsPath() {
        var line = "PRODUCT delete 3 myProduct 3.99 20";
        var request = parser.parseLine(line);
        assertTrue(request.isPresent());
        assertEquals("/product", request.get().uri().getPath());
    }

    @Test
    void updateProductSetsProperPath() {
        var line = "PRODUCT update 1 name:myProduct price:3.99 quantity:2";
        var request = parser.parseLine(line);
        assertTrue(request.isPresent());
        assertEquals("/product", request.get().uri().getPath());
    }

    @Test
    void updateProductWithSingleFieldReturnsRequest() {
        var line = "PRODUCT update 2 name:granola";
        var request = parser.parseLine(line);
        assertTrue(request.isPresent());
    }

    @Test
    void updateProductWithAllFieldsReturnsRequest() {
        var line = "PRODUCT update 1 name:myProduct price:3.99 quantity:2";
        var request = parser.parseLine(line);
        assertTrue(request.isPresent());
    }
    //endregion
    //region Order Service
    @Test
    void placeOrderWithTooFewArgumentsReturnsNothing() {
        var line = "ORDER place 1";
        var request = parser.parseLine(line);
        assertTrue(request.isEmpty());
    }

    @Test
    void placeOrderWithAllArgumentsReturnsPOSTRequest() {
        var line = "ORDER place 23 1 20";
        var request = parser.parseLine(line);
        assertTrue(request.isPresent());
        assertEquals("POST", request.get().method().toUpperCase());
    }

    //endregion
}