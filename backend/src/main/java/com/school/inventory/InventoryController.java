package com.school.inventory;

import com.school.common.dto.ApiResponse;
import com.school.inventory.dto.*;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // Categories
    @GetMapping("/categories")
    public ApiResponse<List<ItemCategoryDto>> getCategories(@RequestParam(required = false) Long branchId) {
        return ApiResponse.ok("ទាញយកបញ្ជីប្រភេទសម្ភារៈជោគជ័យ", inventoryService.getAllCategories(branchId));
    }

    @PostMapping("/categories")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'STOREKEEPER')")
    public ApiResponse<ItemCategoryDto> createCategory(@Valid @RequestBody CreateItemCategoryRequest req,
                                                      @RequestParam(required = false) Long branchId) {
        return ApiResponse.ok("បង្កើតប្រភេទសម្ភារៈជោគជ័យ", inventoryService.createCategory(req, branchId));
    }

    // Suppliers
    @GetMapping("/suppliers")
    public ApiResponse<List<SupplierDto>> getSuppliers(@RequestParam(required = false) Long branchId) {
        return ApiResponse.ok("ទាញយកបញ្ជីអ្នកផ្គត់ផ្គង់ជោគជ័យ", inventoryService.getAllSuppliers(branchId));
    }

    @PostMapping("/suppliers")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'STOREKEEPER')")
    public ApiResponse<SupplierDto> createSupplier(@Valid @RequestBody CreateSupplierRequest req,
                                                  @RequestParam(required = false) Long branchId) {
        return ApiResponse.ok("បង្កើតអ្នកផ្គត់ផ្គង់ជោគជ័យ", inventoryService.createSupplier(req, branchId));
    }

    // Items
    @GetMapping("/items")
    public ApiResponse<List<ItemDto>> getItems(@RequestParam(required = false) Long branchId) {
        return ApiResponse.ok("ទាញយកបញ្ជីទំនិញជោគជ័យ", inventoryService.getAllItems(branchId));
    }

    @GetMapping("/items/low-stock")
    public ApiResponse<List<ItemDto>> getLowStockItems(@RequestParam(required = false) Long branchId) {
        return ApiResponse.ok("ទាញយកបញ្ជីទំនិញជិតអស់ស្តុកជោគជ័យ", inventoryService.getLowStockItems(branchId));
    }

    @GetMapping("/items/{id}")
    public ApiResponse<ItemDto> getItemById(@PathVariable Long id) {
        return ApiResponse.ok("ទាញយកព័ត៌មានទំនិញជោគជ័យ", inventoryService.getItemById(id));
    }

    @GetMapping("/items/barcode/{code}")
    public ApiResponse<ItemDto> getItemByBarcodeOrSku(@PathVariable String code,
                                                     @RequestParam(required = false) Long branchId) {
        return ApiResponse.ok("ស្វែងរកទំនិញតាម Barcode/SKU ជោគជ័យ", inventoryService.getItemByBarcodeOrSku(code, branchId));
    }

    @PostMapping("/items")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'STOREKEEPER')")
    public ApiResponse<ItemDto> createItem(@Valid @RequestBody CreateItemRequest req,
                                          @RequestParam(required = false) Long branchId,
                                          Authentication auth) {
        String username = auth != null ? auth.getName() : "SYSTEM";
        return ApiResponse.ok("បង្កើតទំនិញជោគជ័យ", inventoryService.createItem(req, branchId, username));
    }

    @PutMapping("/items/{id}")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'STOREKEEPER')")
    public ApiResponse<ItemDto> updateItem(@PathVariable Long id,
                                          @Valid @RequestBody UpdateItemRequest req) {
        return ApiResponse.ok("កែប្រែទំនិញជោគជ័យ", inventoryService.updateItem(id, req));
    }

    // Stock Movements
    @GetMapping("/movements")
    public ApiResponse<List<StockMovementDto>> getMovements(@RequestParam(required = false) Long branchId) {
        return ApiResponse.ok("ទាញយកប្រវត្តិចលនាស្តុកជោគជ័យ", inventoryService.getStockMovements(branchId));
    }

    @PostMapping("/movements")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCHOOL_DIRECTOR', 'STOREKEEPER')")
    public ApiResponse<StockMovementDto> recordMovement(@Valid @RequestBody CreateStockMovementRequest req,
                                                       @RequestParam(required = false) Long branchId,
                                                       Authentication auth) {
        String username = auth != null ? auth.getName() : "SYSTEM";
        return ApiResponse.ok("កត់ត្រាចលនាស្តុកជោគជ័យ", inventoryService.recordStockMovement(req, branchId, username));
    }
}
