package com.school.library.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class CreateBookRequest {

    private String isbn;

    @NotBlank(message = "ចំណងជើងសៀវភៅមិនអាចទទេបានទេ")
    private String title;

    @NotBlank(message = "ឈ្មោះអ្នកនិពន្ធមិនអាចទទេបានទេ")
    private String author;

    @NotBlank(message = "ប្រភេទសៀវភៅមិនអាចទទេបានទេ")
    private String category;

    private String publisher;
    private Integer publishYear;

    @NotNull(message = "ចំនួនក្បាលសរុបមិនអាចទទេបានទេ")
    @Min(value = 1, message = "ចំនួនក្បាលសរុបត្រូវតែធំជាង ឬស្មើ ១")
    private Integer totalCopies;

    private String shelfLocation;
    private BigDecimal price;

    public CreateBookRequest() {
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public Integer getPublishYear() {
        return publishYear;
    }

    public void setPublishYear(Integer publishYear) {
        this.publishYear = publishYear;
    }

    public Integer getTotalCopies() {
        return totalCopies;
    }

    public void setTotalCopies(Integer totalCopies) {
        this.totalCopies = totalCopies;
    }

    public String getShelfLocation() {
        return shelfLocation;
    }

    public void setShelfLocation(String shelfLocation) {
        this.shelfLocation = shelfLocation;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
