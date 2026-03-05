package com.webapp.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
/**
 * <p>
 *
 * </p>
 *
 * @author author
 * @since 2026-01-06
 */
public class Salestable{
    private Integer saleId;

    private Integer orderId;

    private Integer productId;

    private Integer number;

    private BigDecimal price;

    private BigDecimal total;

    private String username;

    private LocalDateTime sDate;

    // 添加商品名称字段
    private String productName;

    public Integer getSaleId() {
        return saleId;
    }

    public void setSaleId(Integer saleId) {
        this.saleId = saleId;
    }
    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }
    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }
    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }
    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
    public LocalDateTime getsDate() {
        return sDate;
    }

    public void setsDate(LocalDateTime sDate) {
        this.sDate = sDate;
    }

    // Getter和Setter方法用于商品名称
    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    @Override
    public String toString() {
        return "Salestable{" +
                "saleId=" + saleId +
                ", orderId=" + orderId +
                ", productId=" + productId +
                ", number=" + number +
                ", price=" + price +
                ", total=" + total +
                ", username=" + username +
                ", sDate=" + sDate +
                ", productName=" + productName +
                "}";
    }
}