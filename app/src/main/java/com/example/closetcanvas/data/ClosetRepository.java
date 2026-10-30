package com.example.closetcanvas.data;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.closetcanvas.data.dao.ClothingItemDAO;
import com.example.closetcanvas.data.dao.HomesDAO;
import com.example.closetcanvas.data.dao.OutfitsDAO;
import com.example.closetcanvas.data.entity.ClothingItem;
import com.example.closetcanvas.data.entity.Homes;
import com.example.closetcanvas.data.entity.OutfitItemCrossRef;
import com.example.closetcanvas.data.entity.Outfits;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ClosetRepository {

    private static volatile ClosetRepository INSTANCE;

    private final HomesDAO homesDao;
    private final ClothingItemDAO clothingItemDao;
    private final OutfitsDAO outfitsDao;

    private final ExecutorService executorService;
    private final Handler mainThreadHandler;

    public interface Callback<T> {
        void onComplete(T result);
    }

    private ClosetRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.homesDao = db.homesDao();
        this.clothingItemDao = db.clothingItemDao();
        this.outfitsDao = db.outfitsDao();

        this.executorService = Executors.newFixedThreadPool(4);
        this.mainThreadHandler = new Handler(Looper.getMainLooper());
    }

    public static ClosetRepository getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (ClosetRepository.class) {
                if (INSTANCE == null) {
                    INSTANCE = new ClosetRepository(context);
                }
            }
        }
        return INSTANCE;
    }

    // HOMES OPERATIONS
    public void insertHome(Homes home, Callback<Long> callback) {
        executorService.execute(() -> {
            long newId = homesDao.insertHome(home);
            if (callback != null) {
                mainThreadHandler.post(() -> callback.onComplete(newId));
            }
        });
    }

    public void updateHome(Homes home, Runnable onComplete) {
        executorService.execute(() -> {
            homesDao.updateHome(home);
            if (onComplete != null) {
                mainThreadHandler.post(onComplete);
            }
        });
    }

    public void deleteHome(Homes home, Runnable onComplete) {
        executorService.execute(() -> {
            homesDao.delete(home);
            if (onComplete != null) {
                mainThreadHandler.post(onComplete);
            }
        });
    }

    public void getAllHomes(Callback<List<Homes>> callback) {
        executorService.execute(() -> {
            List<Homes> homes = homesDao.getAllHomes();
            if (callback != null) {
                mainThreadHandler.post(() -> callback.onComplete(homes));
            }
        });
    }

    // CLOTHING ITEM OPERATIONS
    public void insertClothingItem(ClothingItem item, Runnable onComplete) {
        executorService.execute(() -> {
            clothingItemDao.insert(item);
            if (onComplete != null) {
                mainThreadHandler.post(onComplete);
            }
        });
    }

    public void updateClothingItem(ClothingItem item, Runnable onComplete) {
        executorService.execute(() -> {
            clothingItemDao.update(item);
            if (onComplete != null) {
                mainThreadHandler.post(onComplete);
            }
        });
    }



    public void deleteClothingItems(List<ClothingItem> items, Runnable onComplete) {
        executorService.execute(() -> {
            if (items != null) {
                for (ClothingItem item : items) {
                    clothingItemDao.delete(item);
                }
            }
            if (onComplete != null) {
                mainThreadHandler.post(onComplete);
            }
        });
    }

    public void getAllClothingItems(Callback<List<ClothingItem>> callback) {
        executorService.execute(() -> {
            List<ClothingItem> items = clothingItemDao.getAllItems();
            if (callback != null) {
                mainThreadHandler.post(() -> callback.onComplete(items));
            }
        });
    }

    public void getItemsByHome(int homeId, Callback<List<ClothingItem>> callback) {
        executorService.execute(() -> {
            List<ClothingItem> items = clothingItemDao.getItemsByHome(homeId);
            if (callback != null) {
                mainThreadHandler.post(() -> callback.onComplete(items));
            }
        });
    }

    // OUTFITS & STYLE CANVAS OPERATIONS
    public void saveOutfitWithItems(Outfits outfit, List<ClothingItem> items, Callback<Long> callback) {
        executorService.execute(() -> {
            long outfitId = outfitsDao.insertOutfit(outfit);

            if (items != null && !items.isEmpty()) {
                List<OutfitItemCrossRef> crossRefs = new ArrayList<>();
                for (ClothingItem item : items) {
                    crossRefs.add(new OutfitItemCrossRef((int) outfitId, item.getId()));
                }
                outfitsDao.insertOutfitItemCrossRefs(crossRefs);
            }

            if (callback != null) {
                mainThreadHandler.post(() -> callback.onComplete(outfitId));
            }
        });
    }

    public void updateOutfit(Outfits outfit, Runnable onComplete) {
        executorService.execute(() -> {
            outfitsDao.updateOutfit(outfit);
            if (onComplete != null) {
                mainThreadHandler.post(onComplete);
            }
        });
    }

    public void deleteOutfit(Outfits outfit, Runnable onComplete) {
        executorService.execute(() -> {
            outfitsDao.delete(outfit);
            if (onComplete != null) {
                mainThreadHandler.post(onComplete);
            }
        });
    }

    public void getAllOutfits(Callback<List<Outfits>> callback) {
        executorService.execute(() -> {
            List<Outfits> outfits = outfitsDao.getAllOutfits();
            if (callback != null) {
                mainThreadHandler.post(() -> callback.onComplete(outfits));
            }
        });
    }

    public void getOutfitById(int outfitId, Callback<Outfits> callback) {
        executorService.execute(() -> {
            Outfits outfit = outfitsDao.getOutfitById(outfitId);
            if (callback != null) {
                mainThreadHandler.post(() -> callback.onComplete(outfit));
            }
        });
    }

    public void getOutfitsByOccasion(String occasionTag, Callback<List<Outfits>> callback) {
        executorService.execute(() -> {
            List<Outfits> outfits = outfitsDao.getOutfitsByOccasion(occasionTag);
            if (callback != null) {
                mainThreadHandler.post(() -> callback.onComplete(outfits));
            }
        });
    }

    public void getClothingItemsForOutfit(int outfitId, Callback<List<ClothingItem>> callback) {
        executorService.execute(() -> {
            List<ClothingItem> items = outfitsDao.getClothingItemsForOutfit(outfitId);
            if (callback != null) {
                mainThreadHandler.post(() -> callback.onComplete(items));
            }
        });
    }
}
