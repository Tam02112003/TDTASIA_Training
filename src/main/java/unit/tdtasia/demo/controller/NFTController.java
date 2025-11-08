package unit.tdtasia.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import unit.tdtasia.demo.service.NFTService;

@RestController
@RequestMapping("/nft")
public class NFTController {

   @Autowired
   private NFTService nftService;

   @PostMapping("/deploy")
   public ResponseEntity<String> deployNFTContract() {
       try {
           String contractAddress = nftService.deployNFTContract();
           return ResponseEntity.ok("NFT contract deployed at: " + contractAddress);
       } catch (Exception e) {
           return ResponseEntity.internalServerError().body("Error deploying NFT contract: " + e.getMessage());
       }
   }

   @PostMapping("/mint")
   public ResponseEntity<String> mintNFT(@RequestParam String contractAddress, @RequestParam String toAddress, @RequestParam String tokenURI) {
       try {
           String result = nftService.mintNFT(contractAddress, toAddress, tokenURI);
           return ResponseEntity.ok(result);
       } catch (Exception e) {
           return ResponseEntity.internalServerError().body("Error minting NFT: " + e.getMessage());
       }
   }
}
