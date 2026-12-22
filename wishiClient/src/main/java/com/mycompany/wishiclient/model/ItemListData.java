/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiclient.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 *
 * @author mohme
 */
public class ItemListData {
    
    private  List<Item> items = new ArrayList<>();
    private  List<Category> categories =  new ArrayList<>();
    private  Map<Integer, String> categoryNames = new HashMap<>();
    
    
    public ItemListData(List<Item> items, List<Category> categories){
        this.items = items;
        this.categories = categories;
//        for (Category category : categories) {
//            categoryNames.put(category.getCategoryId(), category.getName());
//        }
    
    }
    
    public ItemListData(){}
    
    public List<Item> getItems() {
        return items;
    }

    public Map<Integer, String> getCategoryNames() {
         return categories.stream()
                .collect(Collectors.toMap(Category::getCategoryId, Category::getName));
    }
    
    public List<Category> getCategories() {
        return categories;
    }
    
    public void setCategories(List<Category> categories) {
        this.categories = categories;
    }
    
     public void setItems(List<Item> items) {
        this.items = items;
    }
    
}
