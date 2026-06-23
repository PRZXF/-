package com.office.shopping.util;

import com.office.shopping.service.ProductService;
import com.office.shopping.model.Product;
import java.util.List;

public class TestProductSearch {
    public static void main(String[] args) {
        ProductService service = new ProductService();
        
        // 测试搜索笔记本电脑
        System.out.println("=== 测试搜索关键词: laptop ===");
        List<Product> results1 = service.searchProducts("laptop");
        System.out.println("找到 " + results1.size() + " 个商品");
        for (Product p : results1) {
            System.out.println("  - " + p.getName() + " (ID: " + p.getId() + ")");
        }
        
        System.out.println("\n=== 测试搜索关键词: 笔记本 ===");
        List<Product> results2 = service.searchProducts("笔记本");
        System.out.println("找到 " + results2.size() + " 个商品");
        for (Product p : results2) {
            System.out.println("  - " + p.getName() + " (ID: " + p.getId() + ")");
        }
        
        System.out.println("\n=== 测试搜索关键词: 电脑 ===");
        List<Product> results3 = service.searchProducts("电脑");
        System.out.println("找到 " + results3.size() + " 个商品");
        for (Product p : results3) {
            System.out.println("  - " + p.getName() + " (ID: " + p.getId() + ")");
        }
        
        System.out.println("\n=== 测试搜索关键词: MacBook ===");
        List<Product> results4 = service.searchProducts("MacBook");
        System.out.println("找到 " + results4.size() + " 个商品");
        for (Product p : results4) {
            System.out.println("  - " + p.getName() + " (ID: " + p.getId() + ")");
        }
    }
}