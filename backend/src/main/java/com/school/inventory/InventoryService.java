package com.school.inventory;

import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.inventory.dto.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class InventoryService {

    private final ItemCategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final ItemRepository itemRepository;
    private final StockMovementRepository stockMovementRepository;

    public InventoryService(ItemCategoryRepository categoryRepository,
                            SupplierRepository supplierRepository,
                            ItemRepository itemRepository,
                            StockMovementRepository stockMovementRepository) {
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
        this.itemRepository = itemRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    // ==========================================
    // 1. ប្រភេទសម្ភារៈ (CATEGORIES)
    // ==========================================
    @Transactional(readOnly = true)
    public List<ItemCategoryDto> getAllCategories(Long branchId) {
        Long bId = branchId != null ? branchId : 1L;
        return categoryRepository.findByBranchIdAndIsDeletedOrderByCodeAsc(bId, 0)
                .stream().map(this::toCategoryDto).collect(Collectors.toList());
    }

    @Transactional
    public ItemCategoryDto createCategory(CreateItemCategoryRequest req, Long branchId) {
        Long bId = branchId != null ? branchId : 1L;
        if (categoryRepository.existsByCodeAndBranchIdAndIsDeleted(req.getCode().trim().toUpperCase(), bId, 0)) {
            throw new BadRequestException("កូដប្រភេទសម្ភារៈ '" + req.getCode() + "' មានរួចហើយ!");
        }

        ItemCategory cat = new ItemCategory();
        cat.setCode(req.getCode().trim().toUpperCase());
        cat.setNameKm(req.getNameKm().trim());
        cat.setNameEn(req.getNameEn());
        cat.setDescription(req.getDescription());
        cat.setIsActive(req.getIsActive() != null ? req.getIsActive() : 1);
        cat.setBranchId(bId);

        return toCategoryDto(categoryRepository.save(cat));
    }

    // ==========================================
    // 2. អ្នកផ្គត់ផ្គង់ (SUPPLIERS)
    // ==========================================
    @Transactional(readOnly = true)
    public List<SupplierDto> getAllSuppliers(Long branchId) {
        Long bId = branchId != null ? branchId : 1L;
        return supplierRepository.findByBranchIdAndIsDeletedOrderByNameKmAsc(bId, 0)
                .stream().map(this::toSupplierDto).collect(Collectors.toList());
    }

    @Transactional
    public SupplierDto createSupplier(CreateSupplierRequest req, Long branchId) {
        Long bId = branchId != null ? branchId : 1L;
        if (supplierRepository.existsByCodeAndBranchIdAndIsDeleted(req.getCode().trim().toUpperCase(), bId, 0)) {
            throw new BadRequestException("កូដអ្នកផ្គត់ផ្គង់ '" + req.getCode() + "' មានរួចហើយ!");
        }

        Supplier sup = new Supplier();
        sup.setCode(req.getCode().trim().toUpperCase());
        sup.setNameKm(req.getNameKm().trim());
        sup.setContactPerson(req.getContactPerson());
        sup.setPhone(req.getPhone());
        sup.setEmail(req.getEmail());
        sup.setAddress(req.getAddress());
        sup.setIsActive(req.getIsActive() != null ? req.getIsActive() : 1);
        sup.setBranchId(bId);

        return toSupplierDto(supplierRepository.save(sup));
    }

    // ==========================================
    // 3. ទំនិញ & ស្តុក (ITEMS)
    // ==========================================
    @Transactional(readOnly = true)
    public List<ItemDto> getAllItems(Long branchId) {
        Long bId = branchId != null ? branchId : 1L;
        return itemRepository.findByBranchIdAndIsDeletedOrderByNameKmAsc(bId, 0)
                .stream().map(this::toItemDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ItemDto> getLowStockItems(Long branchId) {
        Long bId = branchId != null ? branchId : 1L;
        return itemRepository.findLowStockItems(bId)
                .stream().map(this::toItemDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ItemDto getItemById(Long id) {
        Item item = itemRepository.findById(id)
                .filter(i -> i.getIsDeleted() == 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញទំនិញ ID: " + id));
        return toItemDto(item);
    }

    @Transactional(readOnly = true)
    public ItemDto getItemByBarcodeOrSku(String code, Long branchId) {
        Long bId = branchId != null ? branchId : 1L;
        String cleanCode = code.trim();
        return itemRepository.findByBarcodeAndBranchIdAndIsDeleted(cleanCode, bId, 0)
                .or(() -> itemRepository.findBySkuAndBranchIdAndIsDeleted(cleanCode, bId, 0))
                .map(this::toItemDto)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញទំនិញជាមួយ Barcode/SKU: " + code));
    }

    @Transactional
    public ItemDto createItem(CreateItemRequest req, Long branchId, String username) {
        Long bId = branchId != null ? branchId : 1L;
        if (itemRepository.existsBySkuAndBranchIdAndIsDeleted(req.getSku().trim().toUpperCase(), bId, 0)) {
            throw new BadRequestException("លេខកូដ SKU '" + req.getSku() + "' មានរួចហើយ!");
        }

        ItemCategory cat = categoryRepository.findById(req.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញប្រភេទសម្ភារៈ ID: " + req.getCategoryId()));

        Item item = new Item();
        item.setSku(req.getSku().trim().toUpperCase());
        item.setBarcode(req.getBarcode() != null ? req.getBarcode().trim() : null);
        item.setNameKm(req.getNameKm().trim());
        item.setNameEn(req.getNameEn());
        item.setCategory(cat);
        item.setUnit(req.getUnit().trim());
        item.setCostPrice(req.getCostPrice());
        item.setPrice(req.getPrice());
        item.setStockQty(req.getInitialStock() != null ? req.getInitialStock() : 0);
        item.setMinQty(req.getMinQty() != null ? req.getMinQty() : 5);
        item.setImageUrl(req.getImageUrl());
        item.setIsActive(req.getIsActive() != null ? req.getIsActive() : 1);
        item.setBranchId(bId);

        Item saved = itemRepository.save(item);

        // Record initial stock movement if initialStock > 0
        if (saved.getStockQty() > 0) {
            StockMovement sm = new StockMovement();
            sm.setItem(saved);
            sm.setMovementType("IN");
            sm.setQty(saved.getStockQty());
            sm.setRefNo("INIT-" + saved.getSku());
            sm.setMovedAt(LocalDateTime.now());
            sm.setMovedBy(username != null ? username : "SYSTEM");
            sm.setNote("ស្តុកដំបូងពីការបង្កើតទំនិញ");
            sm.setBranchId(bId);
            stockMovementRepository.save(sm);
        }

        return toItemDto(saved);
    }

    @Transactional
    public ItemDto updateItem(Long id, UpdateItemRequest req) {
        Item item = itemRepository.findById(id)
                .filter(i -> i.getIsDeleted() == 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញទំនិញ ID: " + id));

        ItemCategory cat = categoryRepository.findById(req.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញប្រភេទសម្ភារៈ ID: " + req.getCategoryId()));

        item.setBarcode(req.getBarcode() != null ? req.getBarcode().trim() : null);
        item.setNameKm(req.getNameKm().trim());
        item.setNameEn(req.getNameEn());
        item.setCategory(cat);
        item.setUnit(req.getUnit().trim());
        item.setCostPrice(req.getCostPrice());
        item.setPrice(req.getPrice());
        if (req.getMinQty() != null) item.setMinQty(req.getMinQty());
        if (req.getImageUrl() != null) item.setImageUrl(req.getImageUrl());
        if (req.getIsActive() != null) item.setIsActive(req.getIsActive());

        return toItemDto(itemRepository.save(item));
    }

    // ==========================================
    // 4. ចលនាស្តុក (STOCK MOVEMENTS)
    // ==========================================
    @Transactional(readOnly = true)
    public List<StockMovementDto> getStockMovements(Long branchId) {
        Long bId = branchId != null ? branchId : 1L;
        return stockMovementRepository.findByBranchIdAndIsDeletedOrderByMovedAtDesc(bId, 0)
                .stream().map(this::toMovementDto).collect(Collectors.toList());
    }

    @Transactional
    public StockMovementDto recordStockMovement(CreateStockMovementRequest req, Long branchId, String username) {
        Long bId = branchId != null ? branchId : 1L;
        Item item = itemRepository.findById(req.getItemId())
                .filter(i -> i.getIsDeleted() == 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញទំនិញ ID: " + req.getItemId()));

        String type = req.getMovementType().toUpperCase();
        int qty = req.getQty();

        if ("IN".equals(type)) {
            item.setStockQty(item.getStockQty() + qty);
        } else if ("OUT".equals(type)) {
            if (item.getStockQty() < qty) {
                throw new BadRequestException("ស្តុកទំនិញមិនគ្រប់គ្រាន់ឡើយ! មានក្នុងស្តុក " + item.getStockQty() + " " + item.getUnit() + " តែប៉ុណ្ណោះ។");
            }
            item.setStockQty(item.getStockQty() - qty);
        } else if ("ADJUST".equals(type)) {
            // In adjust, qty represents the target stock count
            int diff = qty - item.getStockQty();
            item.setStockQty(qty);
            qty = diff; // record actual difference
        } else {
            throw new BadRequestException("ប្រភេទចលនាស្តុកមិនត្រឹមត្រូវ: " + type);
        }

        itemRepository.save(item);

        Supplier supplier = null;
        if (req.getSupplierId() != null) {
            supplier = supplierRepository.findById(req.getSupplierId()).orElse(null);
        }

        StockMovement sm = new StockMovement();
        sm.setItem(item);
        sm.setMovementType(type);
        sm.setQty(qty);
        sm.setSupplier(supplier);
        sm.setRefNo(req.getRefNo() != null ? req.getRefNo() : "SM-" + System.currentTimeMillis());
        sm.setMovedAt(LocalDateTime.now());
        sm.setMovedBy(username != null ? username : "SYSTEM");
        sm.setNote(req.getNote());
        sm.setBranchId(bId);

        return toMovementDto(stockMovementRepository.save(sm));
    }

    // ==========================================
    // MAPPERS
    // ==========================================
    private ItemCategoryDto toCategoryDto(ItemCategory cat) {
        ItemCategoryDto dto = new ItemCategoryDto();
        dto.setId(cat.getId());
        dto.setCode(cat.getCode());
        dto.setNameKm(cat.getNameKm());
        dto.setNameEn(cat.getNameEn());
        dto.setDescription(cat.getDescription());
        dto.setIsActive(cat.getIsActive());
        return dto;
    }

    private SupplierDto toSupplierDto(Supplier sup) {
        SupplierDto dto = new SupplierDto();
        dto.setId(sup.getId());
        dto.setCode(sup.getCode());
        dto.setNameKm(sup.getNameKm());
        dto.setContactPerson(sup.getContactPerson());
        dto.setPhone(sup.getPhone());
        dto.setEmail(sup.getEmail());
        dto.setAddress(sup.getAddress());
        dto.setIsActive(sup.getIsActive());
        return dto;
    }

    private ItemDto toItemDto(Item item) {
        ItemDto dto = new ItemDto();
        dto.setId(item.getId());
        dto.setSku(item.getSku());
        dto.setBarcode(item.getBarcode());
        dto.setNameKm(item.getNameKm());
        dto.setNameEn(item.getNameEn());
        dto.setCategoryId(item.getCategory() != null ? item.getCategory().getId() : null);
        dto.setCategoryNameKm(item.getCategory() != null ? item.getCategory().getNameKm() : null);
        dto.setUnit(item.getUnit());
        dto.setCostPrice(item.getCostPrice());
        dto.setPrice(item.getPrice());
        dto.setStockQty(item.getStockQty());
        dto.setMinQty(item.getMinQty());
        dto.setLowStock(item.getStockQty() <= item.getMinQty());
        dto.setImageUrl(item.getImageUrl());
        dto.setIsActive(item.getIsActive());
        return dto;
    }

    private StockMovementDto toMovementDto(StockMovement sm) {
        StockMovementDto dto = new StockMovementDto();
        dto.setId(sm.getId());
        dto.setItemId(sm.getItem() != null ? sm.getItem().getId() : null);
        dto.setItemSku(sm.getItem() != null ? sm.getItem().getSku() : null);
        dto.setItemNameKm(sm.getItem() != null ? sm.getItem().getNameKm() : null);
        dto.setMovementType(sm.getMovementType());
        dto.setQty(sm.getQty());
        dto.setSupplierId(sm.getSupplier() != null ? sm.getSupplier().getId() : null);
        dto.setSupplierNameKm(sm.getSupplier() != null ? sm.getSupplier().getNameKm() : null);
        dto.setRefNo(sm.getRefNo());
        dto.setMovedAt(sm.getMovedAt());
        dto.setMovedBy(sm.getMovedBy());
        dto.setNote(sm.getNote());
        return dto;
    }
}
