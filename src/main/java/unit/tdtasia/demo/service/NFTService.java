package unit.tdtasia.demo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;
import org.web3j.tx.RawTransactionManager;
import org.web3j.tx.TransactionManager;
import org.web3j.tx.gas.DefaultGasProvider;
import jakarta.annotation.PostConstruct;
import unit.tdtasia.demo.contracts.MyNFT;



@Service
public class NFTService {

    @Value("${ethereum.rpc.url}")
    private String rpcUrl;

    @Value("${ethereum.wallet.private-key}")
    private String privateKey;

    private Web3j web3j;
    private Credentials credentials;
    private TransactionManager transactionManager;

    @PostConstruct
    public void init() {
        this.web3j = Web3j.build(new HttpService(rpcUrl));
        this.credentials = Credentials.create(privateKey);
        this.transactionManager = new RawTransactionManager(web3j, credentials);
        System.out.println("Connected to Ethereum node: " + rpcUrl);
        System.out.println("Wallet address: " + credentials.getAddress());
    }

    public String deployNFTContract() throws Exception {
        // Deploy the contract

        MyNFT contract = MyNFT.deploy(
                web3j,
                transactionManager,
                new DefaultGasProvider(),
                credentials.getAddress() // initialOwner
        ).send();

        String contractAddress = contract.getContractAddress();
        System.out.println("NFT contract deployed at address: " + contractAddress);
        return contractAddress;
    }

    public String mintNFT(String contractAddress, String toAddress, String tokenURI) throws Exception {
        MyNFT contract = MyNFT.load(
                contractAddress,
                web3j,
                transactionManager,
                new DefaultGasProvider()
        );

        // Check if the caller is the owner of the contract
        if (!contract.owner().send().equalsIgnoreCase(credentials.getAddress())) {
            throw new RuntimeException("Only contract owner can mint new tokens.");
        }

        // Mint the NFT
        contract.safeMint(toAddress, tokenURI).send();
        System.out.println("NFT minted to " + toAddress + " with URI " + tokenURI);
        return "NFT minted successfully!";
    }
}
