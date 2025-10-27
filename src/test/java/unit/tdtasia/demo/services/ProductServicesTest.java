package unit.tdtasia.demo.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.platform.commons.logging.LoggerFactory;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import unit.tdtasia.demo.dto.ProductUpdateRequest;
import unit.tdtasia.demo.entity.Product;
import unit.tdtasia.demo.repository.ProductRepository;
import unit.tdtasia.demo.service.BlockChainServices;
import unit.tdtasia.demo.service.ProductServices;
import unit.tdtasia.demo.service.UserKeyServices;
import unit.tdtasia.demo.utils.exception.ResourceNotFoundException;

import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class ProductServicesTest {
    @Mock
    private ProductRepository productRepository;
    @Mock
    private BlockChainServices blockChainServices;
    @Mock
    private UserKeyServices userKeyServices;
    @InjectMocks
    private ProductServices productServices;

    private Product mockProduct;

    @BeforeEach
    void setUp(){
        MockitoAnnotations.openMocks(this);

        mockProduct = new Product();
        mockProduct.setId(1L);
        mockProduct.setName("Test Product");
        mockProduct.setDescription("Test Description");
        mockProduct.setImgUrl("test.jpg");
        mockProduct.setActive(true);
        mockProduct.setOwner("testOwner");
        mockProduct.setTokenId("1234-5678");
    }

    @Test
    void testGetAllProducts_shouldReturnOnlyActive(){
        Product inactive = new Product();
        inactive.setActive(false);
        when(productRepository.findAll()).thenReturn(List.of(mockProduct, inactive));
        List<Product> result = productServices.getAllProducts();
        assertEquals(1, result.size());
        assertTrue(result.get(0).isActive());
        verify(productRepository, times(1)).findAll();
    }

    @Test
    void testGetProductById_shouldThrowNotFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productServices.getProductById(1L));
    }

    @Test
    void testGetProductById_shouldReturnOnlyActive(){
        Product inactive = new Product();
        inactive.setActive(false);
        when(productRepository.findById(1L)).thenReturn(Optional.of(mockProduct));
        Product result = productServices.getProductById(1L);
        assertTrue(result.isActive());
        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    void testCreateProduct_shouldSaveSuccessfully() {
        when(productRepository.save(any(Product.class))).thenAnswer(i -> i.getArguments()[0]);

        Product result = productServices.createProducts(mockProduct, "testOwner");

        assertNotNull(result.getTokenId());
        assertEquals("testOwner", result.getOwner());
        verify(blockChainServices, times(1)).addBlock(anyString());
    }

    @Test
    void testCreateProduct_shouldThrowWhenNameMissing() {
        mockProduct.setName(null);

        assertThrows(IllegalArgumentException.class, () ->
                productServices.createProducts(mockProduct, "testOwner")
        );
    }


    @Test
    void testEditProduct_shouldUpdateFields() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(mockProduct));
        when(productRepository.save(any(Product.class))).thenAnswer(i -> i.getArguments()[0]);

        ProductUpdateRequest req = new ProductUpdateRequest();
        req.setName("Test Product Updated");
        req.setDescription("Updated Product desc");
        req.setImgUrl("new.png");

        Product result = productServices.editProducts(1L, req);

        assertEquals("Test Product Updated", result.getName());
        assertEquals("Updated Product desc", result.getDescription());
    }

    @Test
    void testEditProduct_notFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productServices.editProducts(1L, new ProductUpdateRequest()));
    }

    @Test
    void testDeleteProduct_shouldSetInactive() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(mockProduct));

        productServices.deleteProducts(1L);

        assertFalse(mockProduct.isActive());
        verify(blockChainServices, times(1)).addBlock(anyString());
        verify(productRepository, times(1)).save(mockProduct);
    }

    @Test
    void testDeleteProduct_notFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productServices.deleteProducts(1L));
    }
}
