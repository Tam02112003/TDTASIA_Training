package unit.tdtasia.demo.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import unit.tdtasia.demo.dto.request.ProductRequest;
import unit.tdtasia.demo.dto.request.ProductUpdateRequest;
import unit.tdtasia.demo.entity.Product;
import unit.tdtasia.demo.service.ProductServices;
import lombok.extern.slf4j.Slf4j;
import unit.tdtasia.demo.utils.response.ApiResponseWrapper;

@Slf4j
@RestController
@RequestMapping("api/products")
@Tag(name = "Product API", description = "Management of Product")
public class ProductController {
    private final ProductServices productServices;

    public ProductController(ProductServices productServices) {
        this.productServices = productServices;
    }

    @Operation(
            summary = "Get all NFT products",
            description = "Fetch all NFT in store"
    )
    @GetMapping
    @ApiResponseWrapper("Fetched all products successfully")
    public Object getAllProducts() {
        return productServices.getAllProducts();
    }

    @Operation(
            summary = "Get product by id",
            description = "Fetch NFT by id"
    )
    @GetMapping("/{id}")
    @ApiResponseWrapper("Fetched product by id successfully")
    public Object getProductById(@PathVariable Long id) {
        return productServices.getProductById(id);
    }

    @Operation(
            summary = "Add new product to store",
            description = "Add new product to store"
            ,requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody,
            responses = {
                @ApiResponse(responseCode = "200", description = "Fetched all blocks successfully"),
                @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @PostMapping
    @PreAuthorize("hasAuthority('USER')")
    @ApiResponseWrapper("Created product successfully")
    public Object createProducts(@Valid @RequestBody ProductRequest request) {
        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setImgUrl(request.getImgUrl());
        product.setOwner(request.getOwner());
        return productServices.createProducts(product, request.getOwner());
    }

    @Operation(
            summary = "Edit product by id",
            description = "Edit product by id",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Edited product successfully"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            },
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody
    )
    @PutMapping("/{id}")
    @ApiResponseWrapper("Edited product successfully")
    public Object editProducts(@PathVariable Long id,@Valid @RequestBody ProductUpdateRequest updatedProduct) {
        return productServices.editProducts(id, updatedProduct);
    }

    @Operation(
            summary = "Transfer product by id",
            description = "Transfer product by id",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Transferred product successfully"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            },
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody
    )
    @PutMapping("/{id}/transfer")
    @ApiResponseWrapper("Transferred product successfully")
    public Object transferProduct(@PathVariable Long id, @RequestParam String newOwner, @RequestParam String signature) {
        return productServices.transferProduct(id, newOwner, signature);
    }

    @Operation(
            summary = "Delete product by id",
            description = "Delete product by id",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Deleted product successfully"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('USER')")
    @ApiResponseWrapper("Deleted product successfully")
    public Object deleteProducts(@PathVariable Long id) {
        productServices.deleteProducts(id);
        log.info("Deleted product with id: {}", id);
        return null;
    }
}
