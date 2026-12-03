package com.fixfinder.app.repository;

import com.fixfinder.app.models.ServiceCategory;
import com.fixfinder.app.utils.Constants;
import com.fixfinder.app.utils.ErrorMessages;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.WriteBatch;
import java.util.ArrayList;

public class CategoryRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final CollectionReference col = db.collection(Constants.COL_CATEGORIES);

    /** id, name, description, iconKey for the eight categories required by the project specification. */
    private static final String[][] DEFAULTS = {
            {"phone_repair", "Phone Repair", "Smartphone screens, batteries, charging ports and software issues.", "phone"},
            {"laptop_computer_repair", "Laptop and Computer Repair", "Laptops and desktops: hardware, software, charging and network problems.", "laptop"},
            {"appliance_repair", "Appliance Repair", "Refrigerators, washing machines, air conditioners, TVs and other home appliances.", "appliance"},
            {"motorcycle_repair", "Motorcycle Repair", "Motorcycle servicing, engine, brake, tire and electrical repair.", "motorcycle"},
            {"plumbing_services", "Plumbing Services", "Leaks, clogged drains, pipe installation and water pump repair.", "plumbing"},
            {"electrical_services", "Electrical Services", "Wiring, outlets, breakers, lighting and electrical troubleshooting.", "electrical"},
            {"automotive_repair", "Automotive Repair", "Car servicing, diagnostics, brakes, tires and body work.", "car"},
            {"other_maintenance", "Other Maintenance Services", "General home and property maintenance not covered by other categories.", "tools"}
    };

    /** Loads active categories ordered by sortOrder. */
    public void getAll(Callback<ArrayList<ServiceCategory>> callback) {
        col.orderBy("sortOrder", Query.Direction.ASCENDING).get()
                .addOnSuccessListener(snap -> {
                    ArrayList<ServiceCategory> list = new ArrayList<>();
                    for (ServiceCategory c : snap.toObjects(ServiceCategory.class)) {
                        if (c.isActive()) list.add(c);
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    /**
     * Creates the default categories when the collection is empty. Firestore rules only allow administrators to
     * write categories, so this is called from the administrator dashboard. Returns how many were created.
     */
    public void seedDefaultsIfEmpty(Callback<Integer> callback) {
        col.limit(1).get().addOnSuccessListener(snap -> {
            if (!snap.isEmpty()) {
                callback.onSuccess(0);
                return;
            }
            WriteBatch batch = db.batch();
            for (int i = 0; i < DEFAULTS.length; i++) {
                ServiceCategory c = new ServiceCategory();
                c.setCategoryName(DEFAULTS[i][1]);
                c.setDescription(DEFAULTS[i][2]);
                c.setIconKey(DEFAULTS[i][3]);
                c.setSortOrder(i);
                c.setActive(true);
                batch.set(col.document(DEFAULTS[i][0]), c);
            }
            batch.commit()
                    .addOnSuccessListener(v -> callback.onSuccess(DEFAULTS.length))
                    .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
        }).addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }
}
