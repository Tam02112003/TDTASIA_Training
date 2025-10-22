package unit.tdtasia.demo.controller;

import org.springframework.web.bind.annotation.*;
import unit.tdtasia.demo.dto.ProductRequest;
import unit.tdtasia.demo.dto.ProductUpdateRequest;
import unit.tdtasia.demo.entity.Product;
import unit.tdtasia.demo.service.BlockChainServices;
import unit.tdtasia.demo.service.ProductServices;
import lombok.extern.slf4j.Slf4j;
import unit.tdtasia.demo.utils.response.ApiResponseWrapper;

@Slf4j
@RestController
@RequestMapping("api/products")
public class ProductController {
    private final ProductServices productServices;

    public ProductController(ProductServices productServices) {
        this.productServices = productServices;
    }

    @GetMapping
    @ApiResponseWrapper("Fetched all products successfully")
    public Object getAllProducts() {
        return productServices.getAllProducts();
    }

    @GetMapping("/{id}")
    @ApiResponseWrapper("Fetched product by id successfully")
    public Object getProductById(@PathVariable Long id) {
        return productServices.getProductById(id);
    }

    @PostMapping
    @ApiResponseWrapper("Created product successfully")
    public Object createProducts(@RequestBody ProductRequest request) {
        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setImgUrl(request.getImgUrl());
        product.setOwner(request.getOwner());
        return productServices.createProducts(product, request.getOwner());
    }

    @PutMapping("/{id}")
    @ApiResponseWrapper("Edited product successfully")
    public Object editProducts(@PathVariable Long id, @RequestBody ProductUpdateRequest updatedProduct) {
        return productServices.editProducts(id, updatedProduct);
    }

    @PutMapping("/{id}/transfer")
    @ApiResponseWrapper("Transferred product successfully")
    public Object transferProduct(@PathVariable Long id, @RequestParam String newOwner, @RequestParam String signature) {
        return productServices.transferProduct(id, newOwner, signature);
    }


    @DeleteMapping("/{id}")
    @ApiResponseWrapper("Deleted product successfully")
    public Object deleteProducts(@PathVariable Long id) {
        productServices.deleteProducts(id);
        log.info("Deleted product with id: {}", id);
        return null;
    }
}
