
package com.oshistock.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.oshistock.backend.model.Store;

@Service
public class StoreService {

    private final List<Store> stores = List.of(
        new Store(1, "Happy Music", "Tokyo", "1234 Shibuya"),
        new Store(2, "Happy Music", "Tokyo", "3456 Shinjuku"),
        new Store(3, "Real Records", "Aichi", "1-34 Nagoya")
    );

    public List<Store> getAllStores() {
        return stores;
    }

    public Store getStoreById(long storeId) {
        for (Store store : stores) {
            if (store.getStoreId() == storeId) {
                return store;
            }
        }
        return null;
    }
}
