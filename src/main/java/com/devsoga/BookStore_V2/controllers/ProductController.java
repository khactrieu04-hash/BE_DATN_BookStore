package com.devsoga.BookStore_V2.controllers;

import com.devsoga.BookStore_V2.payload.respone.BaseRespone;
import com.devsoga.BookStore_V2.services.ProductService;
import com.devsoga.BookStore_V2.dtos.requests.ProductRequest;
import com.devsoga.BookStore_V2.dtos.requests.ProductCreateRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@RestController
@RequestMapping("/v1/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Value("${upload.directory:src/main/resources/static/uploads}")
    private String uploadDirectory;

    // GET /api/products - list all products
    @GetMapping("")
    public BaseRespone getAllProducts() {
        return productService.getAllProducts();
    }

    // GET /api/products/{productCode} - get single product by code
    @GetMapping("/{productCode}")
    public BaseRespone getProductByProductCode(@PathVariable("productCode") String productCode) {
        return productService.getProductByProductCode(productCode);
    }


    // GET /v1/api/products/search?q=keyword - search products by name, description or code
    @GetMapping("/search")
    public BaseRespone searchProducts(@org.springframework.web.bind.annotation.RequestParam(value = "q", required = false) String q) {
        return productService.searchProducts(q);
    }

    // GET /v1/api/products/by-category/{categoryCode} - get products by category
    @GetMapping("/by-category/{categoryCode}")
    public BaseRespone getProductsByCategory(@PathVariable("categoryCode") String categoryCode) {
        return productService.getProductsByCategoryCode(categoryCode);
    }

    // GET /v1/api/products/by-category-type/{categoryType} - get products by category type
    @GetMapping("/by-category-type/{categoryType}")
    public BaseRespone getProductsByCategoryType(@PathVariable("categoryType") String categoryType) {
        return productService.getProductsByCategoryType(categoryType);
    }

    // POST /v1/api/products/create - create a new product (JSON)
    @PostMapping(value = "/create", consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseRespone createProduct(@Valid @RequestBody ProductCreateRequest req) {
        return productService.createProduct(req);
    }

    // POST /v1/api/products/create - create a new product with file upload (multipart)
    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseRespone createProductWithFile(
            @RequestParam("productCode") String productCode,
            @RequestParam("productName") String productName,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "author", required = false) String author,
            @RequestParam(value = "publisher", required = false) String publisher,
            @RequestParam(value = "categoryCode", required = false) String categoryCode,
            @RequestParam(value = "promotionCode", required = false) String promotionCode,
            @RequestParam(value = "status", required = false, defaultValue = "true") Boolean status,
            @RequestParam(value = "image", required = false) MultipartFile imageFile) {
        
        try {
            ProductCreateRequest req = new ProductCreateRequest();
            req.setProductCode(productCode);
            req.setProductName(productName);
            req.setDescription(description);
            req.setAuthor(author);
            req.setPublisher(publisher);
            req.setCategoryCode(categoryCode);
            req.setPromotionCode(promotionCode);
            req.setStatus(status);

            // Handle file upload if provided
            if (imageFile != null && !imageFile.isEmpty()) {
                String imagePath = saveImageFile(imageFile, categoryCode);
                req.setImage(imagePath);
            }

            return productService.createProduct(req);
        } catch (Exception e) {
            BaseRespone response = new BaseRespone();
            response.setStatusCode(500);
            response.setMessage("Error creating product: " + e.getMessage());
            return response;
        }
    }

    // PUT /v1/api/products/{productCode} - update product
    @PostMapping("update/{productCode}")
    public BaseRespone updateProduct(@PathVariable("productCode") String productCode, @Valid @RequestBody ProductRequest req) {
        return productService.updateProduct(productCode, req);
    }

    // DELETE /v1/api/products/{productCode} - delete product
    @PostMapping("delete/{productCode}")
    public BaseRespone deleteProduct(@PathVariable("productCode") String productCode) {
        return productService.deleteProduct(productCode);
    }

    private String saveImageFile(MultipartFile file, String categoryCode) throws IOException {
        // Create directory structure based on category
        String categoryFolder = categoryCode != null ? getCategoryFolder(categoryCode) : "General";
        Path uploadPath = Paths.get(uploadDirectory, categoryFolder);
        
        // Create directories if they don't exist
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Generate unique filename
        String originalFilename = file.getOriginalFilename();
        String fileExtension = originalFilename != null ? 
            originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
        String uniqueFilename = UUID.randomUUID().toString() + fileExtension;
        
        // Save file
        Path filePath = uploadPath.resolve(uniqueFilename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        
        // Return relative path for database storage
        return "/uploads/" + categoryFolder + "/" + uniqueFilename;
    }

    private String getCategoryFolder(String categoryCode) {
        // Map category codes to folder names based on existing structure
        switch (categoryCode) {
            case "LSP01": return "Romance";
            case "LSP02": return "Horror";
            case "LSP03": return "Fantasy";
            case "LSP04": return "Business";
            case "LSP05": return "Drama";
            case "LSP06": return "Biography";
            case "LSP07": return "Cook";
            case "LSP08": return "Poetry";
            case "LSP09": return "Art";
            case "LSP10": return "Architecture";
            case "LSP11": return "Modelkit";
            case "LSP12": return "Figure";
            case "LSP13": return "Calculator";
            case "LSP14": return "Note";
            case "LSP15": return "Watch";
            case "LSP16": return "Pen";
            case "LSP17": return "Draw";
            case "LSP18": return "Studentbook";
            case "LSP19": return "CompaEke";
            case "LSP20": return "PencilEraser";
            default: return "General";
        }
    }
}
