package com.omni.transactionLogger.TransactionLoggerManagement;

import com.omni.transactionLogger.TransactionLoggerManagement.controller.AccountController;
import com.omni.transactionLogger.TransactionLoggerManagement.controller.TransactionController;
import com.omni.transactionLogger.TransactionLoggerManagement.dto.AccountRequestDto;
import com.omni.transactionLogger.TransactionLoggerManagement.dto.AccountResponseDto;
import com.omni.transactionLogger.TransactionLoggerManagement.dto.TransactionRequestDto;
import com.omni.transactionLogger.TransactionLoggerManagement.dto.TransactionResponseDto;
import com.omni.transactionLogger.TransactionLoggerManagement.repositaries.AccountRepo;
import com.omni.transactionLogger.TransactionLoggerManagement.repositaries.TransactionRepo;
import com.omni.transactionLogger.TransactionLoggerManagement.service.AccountService;
import com.omni.transactionLogger.TransactionLoggerManagement.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestReporter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TransactionLoggerManagementApplicationTests {

    @Autowired
    private AccountService accountService;
    @Autowired
    private TransactionService transactionService;
    @Autowired
    private AccountRepo accountRepo;
    @Autowired
    private TransactionRepo transactionRepo;
    @Autowired
    private AccountController accountController;
    @Autowired
    private TransactionController transactionController;
    @Autowired
    private TestRestTemplate template;
	@Test
	void testWithMain() {
       assertDoesNotThrow(()->TransactionLoggerManagementApplication.main(new String[] {}));
	}
   //AccountServiceImp test
    @Test
    public void testWithCreateAccount(){
        String accNum = String.valueOf(System.currentTimeMillis() % 1_000_000_000L);
                                        //it will be generate 11 02 16 digit then this digit will be devide by 10000000
        AccountRequestDto dto=new AccountRequestDto();
        dto.setAccountNumber(accNum);
        dto.setCustomerName("Nikhil");

        ResponseEntity<AccountResponseDto> response=
                template.postForEntity("/accounts/createAccount",dto,AccountResponseDto.class);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("Account created successfully", response.getBody().getMessage());
    }
    @Test
    public void testWithExistingAccount(){
        AccountRequestDto dto=new AccountRequestDto();
        dto.setAccountNumber("123456");
        dto.setCustomerName("Nikhil");
        ResponseEntity<String> response=
                template.postForEntity("/accounts/createAccount",dto,String.class);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().contains("Account with number " + dto.getAccountNumber() + " already exists!"));
    }
    //for getAccount
        @Test
        void testGetAccount() {
            String accNum = String.valueOf(System.currentTimeMillis() % 1_000_000_000L);
            AccountRequestDto request = new AccountRequestDto();
            request.setAccountNumber(accNum);
            request.setCustomerName("Krishna");

            template.postForEntity("/accounts/createAccount", request, AccountResponseDto.class);
            // fetch the account
            ResponseEntity<AccountResponseDto> response =
                    template.getForEntity("/accounts/getAccount/"+accNum, AccountResponseDto.class);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(accNum, response.getBody().getAccountNumber());
            assertEquals("Krishna", response.getBody().getCustomerName());
            assertEquals("Account details fetched successfully", response.getBody().getMessage());
        }
    //AccountServiceImp
    @Test
    void testDepositTransaction() {
        String accNum = String.valueOf(System.currentTimeMillis() % 1_000_000_000L);
        // create account first
        AccountRequestDto accRequest = new AccountRequestDto();
        accRequest.setAccountNumber(accNum);
        accRequest.setCustomerName("Krishna");
        template.postForEntity("/accounts/createAccount", accRequest, AccountResponseDto.class);
        // do a deposit
        TransactionRequestDto txnRequest = new TransactionRequestDto();
        txnRequest.setAmount(1000.0);
        txnRequest.setType("DIPOSITE");

        ResponseEntity<TransactionResponseDto> response =
                template.postForEntity("/transactions/diposite/" + accNum, txnRequest, TransactionResponseDto.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Deposit successful", response.getBody().getMessage());
    }
   // if
    @Test
    void testWithdrawalWithLowercaseTypo() {
        String accNum = String.valueOf(System.currentTimeMillis() % 1_000_000_000L);

        // create account with balance
        AccountRequestDto acc = new AccountRequestDto();
        acc.setAccountNumber(accNum);
        acc.setCustomerName("TypoCase");
        template.postForEntity("/accounts/createAccount", acc, AccountResponseDto.class);

        // deposit some money first
        TransactionRequestDto deposit = new TransactionRequestDto();
        deposit.setAmount(200.0);
        deposit.setType("DIPOSITE");
        template.postForEntity("/transactions/diposite/" + accNum, deposit, TransactionResponseDto.class);

        // withdraw using typo "withdral"
        TransactionRequestDto withdraw = new TransactionRequestDto();
        withdraw.setAmount(50.0);
        withdraw.setType("withdral");

        ResponseEntity<TransactionResponseDto> response =
                template.postForEntity("/transactions/diposite/" + accNum, withdraw, TransactionResponseDto.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Withdrawal successful", response.getBody().getMessage());
    }


    //showTransaction Else if block
    @Test
    void testDepositWithLowercase() {
        String accNum = String.valueOf(System.currentTimeMillis() % 1_000_000_000L);

        AccountRequestDto acc = new AccountRequestDto();
        acc.setAccountNumber(accNum);
        acc.setCustomerName("Harshh");
        template.postForEntity("/accounts/createAccount", acc, AccountResponseDto.class);

        TransactionRequestDto deposit = new TransactionRequestDto();
        deposit.setAmount(100.0);
        deposit.setType("diposite"); // lowercase

        ResponseEntity<TransactionResponseDto> response =
                template.postForEntity("/transactions/diposite/" + accNum, deposit, TransactionResponseDto.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Deposit successful", response.getBody().getMessage());
    }

    @Test
    void testDepositWithCapitalized() {
        String accNum = String.valueOf(System.currentTimeMillis() % 1_000_000_000L);

        AccountRequestDto acc = new AccountRequestDto();
        acc.setAccountNumber(accNum);
        acc.setCustomerName("Capitalized");
        template.postForEntity("/accounts/createAccount", acc, AccountResponseDto.class);

        TransactionRequestDto deposit = new TransactionRequestDto();
        deposit.setAmount(200.0);
        deposit.setType("diposite"); // must match exactly with what service accepts

        ResponseEntity<TransactionResponseDto> response =
                template.postForEntity("/transactions/diposite/" + accNum, deposit, TransactionResponseDto.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Deposit successful", response.getBody().getMessage());
    }
    @Test
    void testDepositWithCapitalized_ForDiposite() {
        String accNum = String.valueOf(System.currentTimeMillis() % 1_000_000_000L);

        AccountRequestDto acc = new AccountRequestDto();
        acc.setAccountNumber(accNum);
        acc.setCustomerName("Manoj");
        template.postForEntity("/accounts/createAccount", acc, AccountResponseDto.class);

        TransactionRequestDto deposit = new TransactionRequestDto();
        deposit.setAmount(200.0);
        deposit.setType("Diposite"); // must match exactly with what service accepts

        ResponseEntity<TransactionResponseDto> response =
                template.postForEntity("/transactions/diposite/" + accNum, deposit, TransactionResponseDto.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Deposit successful", response.getBody().getMessage());
    }


    //
    @Test
    void testWithdrawalFromNonExistingAccount() {
        String accNum = "999999"; // no account
        TransactionRequestDto withdraw = new TransactionRequestDto();
        withdraw.setAmount(100.0);
        withdraw.setType("WITHDRAWL");

        ResponseEntity<String> response =
                template.postForEntity("/transactions/diposite/" + accNum, withdraw, String.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertTrue(response.getBody().contains("Account not found"));
    }

    @Test
    void testWithdrawalWithZeroBalance() {
        String accNum = String.valueOf(System.currentTimeMillis() % 1_000_000_000L);

        // create account with 0 balance
        AccountRequestDto account = new AccountRequestDto();
        account.setAccountNumber(accNum);
        account.setCustomerName("Krishna");
        template.postForEntity("/accounts/createAccount", account, AccountResponseDto.class);

        TransactionRequestDto withdraw = new TransactionRequestDto();
        withdraw.setAmount(100.0);
        withdraw.setType("WITHDRAWL");

        ResponseEntity<String> response =
                template.postForEntity("/transactions/diposite/" + accNum, withdraw, String.class);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().contains("Please make a deposit before attempting a withdrawal"));
    }

    @Test
    void testWithdrawalInsufficientBalance() {
        String accNum = String.valueOf(System.currentTimeMillis() % 1_000_000_000L);

        // create account + deposit 50
        AccountRequestDto acc = new AccountRequestDto();
        acc.setAccountNumber(accNum);
        acc.setCustomerName("Arjun");
        template.postForEntity("/accounts/createAccount", acc, AccountResponseDto.class);

        TransactionRequestDto deposit = new TransactionRequestDto();
        deposit.setAmount(50.0);
        deposit.setType("DIPOSITE");
        template.postForEntity("/transactions/diposite/" + accNum, deposit, TransactionResponseDto.class);

        // withdraw more than balance
        TransactionRequestDto withdraw = new TransactionRequestDto();
        withdraw.setAmount(200.0);
        withdraw.setType("WITHDRAWL");

        ResponseEntity<String> response =
                template.postForEntity("/transactions/diposite/" + accNum, withdraw, String.class);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().contains("Insufficient balance for withdrawal"));
    }

    @Test
    void testInvalidTransactionType() {
        String accNum = String.valueOf(System.currentTimeMillis() % 1_000_000_000L);

        AccountRequestDto acc = new AccountRequestDto();
        acc.setAccountNumber(accNum);
        acc.setCustomerName("Test");
        template.postForEntity("/accounts/createAccount", acc, AccountResponseDto.class);

        TransactionRequestDto txn = new TransactionRequestDto();
        txn.setAmount(100.0);
        txn.setType("XYZ"); // invalid

        ResponseEntity<String> response =
                template.postForEntity("/transactions/diposite/" + accNum, txn, String.class);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().contains("Invalid transaction type"));
    }

    @Test
    void testSuccessfulWithdrawal() {
        String accNum = String.valueOf(System.currentTimeMillis() % 1_000_000_000L);

        // create account + deposit
        AccountRequestDto acc = new AccountRequestDto();
        acc.setAccountNumber(accNum);
        acc.setCustomerName("Sita");
        template.postForEntity("/accounts/createAccount", acc, AccountResponseDto.class);

        TransactionRequestDto deposit = new TransactionRequestDto();
        deposit.setAmount(500.0);
        deposit.setType("DIPOSITE");
        template.postForEntity("/transactions/diposite/" + accNum, deposit, TransactionResponseDto.class);

        // withdraw 200
        TransactionRequestDto withdraw = new TransactionRequestDto();
        withdraw.setAmount(200.0);
        withdraw.setType("WITHDRAWL");

        ResponseEntity<TransactionResponseDto> response =
                template.postForEntity("/transactions/diposite/" + accNum, withdraw, TransactionResponseDto.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Withdrawal successful", response.getBody().getMessage());
    }

    // For getAllTransaction method
    @Test
    void testGetAllTransactionsForExistingAccount() {
        String accNum = String.valueOf(System.currentTimeMillis() % 1_000_000_000L);
        // create account
        AccountRequestDto acc = new AccountRequestDto();
        acc.setAccountNumber(accNum);
        acc.setCustomerName("Test User");
        template.postForEntity("/accounts/createAccount", acc, AccountResponseDto.class);
    // do a deposit so there is at least one transaction
        TransactionRequestDto deposit = new TransactionRequestDto();
        deposit.setAmount(100.0);
        deposit.setType("DIPOSITE");
        template.postForEntity("/transactions/diposite/" + accNum, deposit, TransactionResponseDto.class);

        // fetch transactions
        ResponseEntity<TransactionResponseDto[]> response =
                template.getForEntity("/transactions/allTransactions/" + accNum, TransactionResponseDto[].class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().length > 0);
        assertEquals("DIPOSITE", response.getBody()[0].getType());
    }

    @Test
    void testGetAllTransactionsForNonExistingAccount() {
        String accNum = "999999"; // non-existing account

        ResponseEntity<String> response =
                template.getForEntity("/transactions/allTransactions/" + accNum, String.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertTrue(response.getBody().contains("Account not found"));
    }

    //for findByAccountIdandType
    @Test
    void testFindByAccountIdAndTypeForExistingAccount() {
        String accNum = String.valueOf(System.currentTimeMillis() % 1_000_000_000L);
        // create account
        AccountRequestDto acc = new AccountRequestDto();
        acc.setAccountNumber(accNum);
        acc.setCustomerName("Arjun");
        template.postForEntity("/accounts/createAccount", acc, AccountResponseDto.class);
        // deposit
        TransactionRequestDto deposit = new TransactionRequestDto();
        deposit.setAmount(100.0);
        deposit.setType("DIPOSITE");
        template.postForEntity("/transactions/diposite/" + accNum, deposit, TransactionResponseDto.class);

        // fetch only deposits
        ResponseEntity<TransactionResponseDto[]> response =
                template.getForEntity("/transactions/dHistory/" + accNum, TransactionResponseDto[].class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().length > 0);
        assertEquals("DIPOSITE", response.getBody()[0].getType());
    }
    @Test
    void testFindByAccountIdAndTypeForNonExistingAccount() {
        String accNum = "999999"; // fake account number

        ResponseEntity<String> response =
                template.getForEntity("/transactions/dHistory/" + accNum, String.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertTrue(response.getBody().contains("Account not found"));
    }

    // getAllTransactionById
    @Test
    void testGetTransactionsByTimeForExistingAccount() {
        String accNum = String.valueOf(System.currentTimeMillis() % 1_000_000_000L);

        // create account
        AccountRequestDto acc = new AccountRequestDto();
        acc.setAccountNumber(accNum);
        acc.setCustomerName("Rama");
        template.postForEntity("/accounts/createAccount", acc, AccountResponseDto.class);

        // deposit transaction
        TransactionRequestDto deposit = new TransactionRequestDto();
        deposit.setAmount(100.0);
        deposit.setType("DIPOSITE");
        template.postForEntity("/transactions/diposite/" + accNum, deposit, TransactionResponseDto.class);

        // set time range covering "now"
        LocalDateTime start = LocalDateTime.now().minusMinutes(1);
        LocalDateTime end = LocalDateTime.now().plusMinutes(1);

        String url = String.format(
                "/transactions/getByTime/%s?start=%s&end=%s",
                accNum, start, end
        );

        ResponseEntity<TransactionResponseDto[]> response =
                template.getForEntity(url, TransactionResponseDto[].class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().length > 0);
        assertEquals("DIPOSITE", response.getBody()[0].getType());
    }
    @Test
    void testGetTransactionsByTimeForNonExistingAccount() {
        String accNum = "999999"; // fake account number
        LocalDateTime start = LocalDateTime.now().minusDays(1);
        LocalDateTime end = LocalDateTime.now();

        String url = String.format(
                "/transactions/getByTime/%s?start=%s&end=%s",
                accNum, start, end
        );

        ResponseEntity<String> response =
                template.getForEntity(url, String.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertTrue(response.getBody().contains("Account not found"));
    }

    //Handle valodation
    @Test
    void testTransactionValidationException() {
        String accNum = String.valueOf(System.currentTimeMillis() % 1_000_000_000L);

        AccountRequestDto acc = new AccountRequestDto();
        acc.setAccountNumber(accNum);
        acc.setCustomerName("ValidationTest");
        template.postForEntity("/accounts/createAccount", acc, AccountResponseDto.class);

        // Send invalid DTO to trigger MethodArgumentNotValidException
        TransactionRequestDto invalidDto = new TransactionRequestDto();
        invalidDto.setAmount(0.0);   // violates @Min
        invalidDto.setType(null);     // violates @NotNull

        ResponseEntity<String> response =
                template.postForEntity("/transactions/diposite/" + accNum, invalidDto, String.class);

        // Expect 400 BAD_REQUEST due to validation failure
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().contains("Amount must be greater than zero"));
        assertTrue(response.getBody().contains("Transaction type is required"));
    }

    //controller getWithdralHistory
@Test
void testGetWithdrawlHistory() {
    String accNum = String.valueOf(System.currentTimeMillis() % 1_000_000_000L);

    // Create account
    AccountRequestDto acc = new AccountRequestDto();
    acc.setAccountNumber(accNum);
    acc.setCustomerName("TestUser");
    template.postForEntity("/accounts/createAccount", acc, AccountResponseDto.class);

    // Deposit first so withdrawal can succeed
    TransactionRequestDto deposit = new TransactionRequestDto();
    deposit.setAmount(200.0);
    deposit.setType("DIPOSITE");
    template.postForEntity("/transactions/diposite/" + accNum, deposit, TransactionResponseDto.class);

    // Withdraw now
    TransactionRequestDto withdraw = new TransactionRequestDto();
    withdraw.setAmount(100.0);
    withdraw.setType("WITHDRAWL");
    template.postForEntity("/transactions/diposite/" + accNum, withdraw, TransactionResponseDto.class);

    // Get withdrawal history
    ResponseEntity<TransactionResponseDto[]> response =
            template.getForEntity("/transactions/wHistory/" + accNum, TransactionResponseDto[].class);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertNotNull(response.getBody());
    assertTrue(response.getBody().length >= 1); // now there should be at least 1 withdrawal
    assertEquals("WITHDRAWL", response.getBody()[0].getType());
}






}
