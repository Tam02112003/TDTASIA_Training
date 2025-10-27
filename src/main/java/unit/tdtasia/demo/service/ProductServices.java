package unit.tdtasia.demo.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import unit.tdtasia.demo.dto.request.ProductUpdateRequest;
import unit.tdtasia.demo.entity.Product;
import unit.tdtasia.demo.entity.UserKey;
import unit.tdtasia.demo.repository.ProductRepository;
import unit.tdtasia.demo.repository.UserKeyRepository;
import unit.tdtasia.demo.utils.key.KeyUtils;
import unit.tdtasia.demo.utils.exception.ResourceNotFoundException;
import java.security.PublicKey;
import java.util.*;
import unit.tdtasia.demo.utils.hashing.SignatureUtils;

@Slf4j
@Service
public class ProductServices {
    private final ProductRepository productRepository;
    private final BlockChainServices blockChainServices;
    private final UserKeyRepository userKeyRepository;
    public ProductServices(ProductRepository products_repo, BlockChainServices blockChainServices, UserKeyRepository userKeyRepository) {
        this.productRepository = products_repo;
        this.blockChainServices = blockChainServices;
        this.userKeyRepository = userKeyRepository;
    }

    public List<Product> getAllProducts(){
        return productRepository.findAll()
                .stream()
                .filter(Product::isActive)
                .toList();
    }

    public Product getProductById(Long id){
        return productRepository.findById(id).filter(Product::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
    }

    public Product createProducts(Product product, String owner) {
        Map<String, String> errors = new HashMap<>();

        if (product.getName() == null || product.getName().isBlank()) {
            throw new IllegalArgumentException("field name is required");
        }
        if (product.getImgUrl() == null || product.getImgUrl().isBlank()) {
            throw new IllegalArgumentException("field imgUrl is required");
        }
        if (product.getDescription() == null || product.getDescription().isBlank()) {
            throw new IllegalArgumentException("field description is required");
        }
        if (product.getOwner() ==null || product.getOwner().isBlank()){
            throw new IllegalArgumentException("field owner is required");
        }
        if (!errors.isEmpty()) {
            log.error("Validation errors: {}", errors);
            throw new IllegalArgumentException(errors.toString());
        }
        log.debug("Creating product: {}", product);
        product.setTokenId(UUID.randomUUID().toString());
        product.setOwner(owner);
        Product saved = productRepository.save(product);

        // Ghi block
        try{
        String blockData = String.format(
                "{\"tokenId\":\"%s\",\"name\":\"%s\",\"imageUrl\":\"%s\",\"owner\":\"%s\",\"action\":\"CREATE\"}",
                saved.getTokenId(), saved.getName(), saved.getImgUrl(), saved.getOwner()
        );
        log.debug("Block data: {}", blockData);
        blockChainServices.addBlock(blockData);
        } catch (Exception e){
          log.error("Error writing block: {}",e.getMessage(),e);
          throw new RuntimeException("Error writing block", e);
        }

        return saved;
    }

    public Product editProducts(Long id, ProductUpdateRequest updatedProduct) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
        if (updatedProduct.getName() != null && !updatedProduct.getName().isBlank()) {
            existingProduct.setName(updatedProduct.getName());
        }
        if (updatedProduct.getDescription() != null && !updatedProduct.getDescription().isBlank()) {
            existingProduct.setDescription(updatedProduct.getDescription());
        }
        if (updatedProduct.getImgUrl() != null && !updatedProduct.getImgUrl().isBlank()) {
            existingProduct.setImgUrl(updatedProduct.getImgUrl());
        }
        return productRepository.save(existingProduct);
    }



    public void deleteProducts(Long id){
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
        product.setActive(false);
        productRepository.save(product);

        String blockData = String.format(
                "{\"tokenId\":\"%s\",\"name\":\"%s\",\"imageUrl\":\"%s\",\"description\":\"%s\" ,\"owner\":\"%s\",\"action\":\"DELETE\"}",
                product.getTokenId(), product.getName(), product.getImgUrl(), product.getDescription(), product.getOwner()
        );
        blockChainServices.addBlock(blockData);
    }

    public Product transferProduct(Long productId, String newOwner, String signature){

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", productId));
        UserKey ownerKey = userKeyRepository.findByUsername(product.getOwner())
                .orElseThrow(()-> new RuntimeException("Owner PublicKey not found"));
        PublicKey ownerPublicKey;
        try {
            ownerPublicKey = KeyUtils.getPublicKeyFromString(ownerKey.getPublicKey());
        } catch (Exception e) {
            throw new RuntimeException("Invalid owner Public Key",e);
        }
        boolean isValid = SignatureUtils.verifyProductTransfer(
                product.getOwner(), newOwner, product, signature, ownerPublicKey
        );

        if(!isValid){
            throw new RuntimeException("Invalid signature");
        }

        product.setOwner(newOwner);
        productRepository.save(product);

        String blockData = String.format(
                "{\"tokenId\":\"%s\",\"name\":\"%s\",\"imageUrl\":\"%s\",\"description\":\"%s\", \"owner\":\"%s\",\"action\":\"TRANSFER\"}",
                product.getTokenId(), product.getName(), product.getImgUrl(), product.getDescription(), product.getOwner()
        );
        blockChainServices.addBlock(blockData);
        return product;
    }

}
