package com.fixora.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.fixora.app.database.FixoraDatabaseContract.Categories;
import com.fixora.app.database.FixoraDatabaseContract.Complaints;
import com.fixora.app.database.FixoraDatabaseContract.LearningMaterials;
import com.fixora.app.database.FixoraDatabaseContract.SavedMaterials;
import com.fixora.app.database.FixoraDatabaseContract.Users;
import com.fixora.app.models.Category;
import com.fixora.app.models.Complaint;
import com.fixora.app.models.LearningMaterial;
import com.fixora.app.models.SavedMaterial;
import com.fixora.app.models.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FixoraDatabaseHelper extends SQLiteOpenHelper {

    private static volatile FixoraDatabaseHelper instance;

    public static FixoraDatabaseHelper getInstance(@NonNull Context context) {
        if (instance == null) {
            synchronized (FixoraDatabaseHelper.class) {
                if (instance == null) {
                    instance = new FixoraDatabaseHelper(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    public FixoraDatabaseHelper(@NonNull Context context) {
        super(context, FixoraDatabaseContract.DATABASE_NAME, null, FixoraDatabaseContract.DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(Users.CREATE_TABLE);
        db.execSQL(Categories.CREATE_TABLE);
        db.execSQL(Complaints.CREATE_TABLE);
        db.execSQL(Complaints.CREATE_IDX_USER);
        db.execSQL(Complaints.CREATE_IDX_STATUS);
        db.execSQL(Complaints.CREATE_IDX_CATEGORY);
        db.execSQL(LearningMaterials.CREATE_TABLE);
        db.execSQL(LearningMaterials.CREATE_IDX_CATEGORY);
        db.execSQL(SavedMaterials.CREATE_TABLE);
        db.execSQL(SavedMaterials.CREATE_IDX_USER);

        seedDefaultCategories(db);
        seedDefaultLearningMaterials(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Handle incremental schema migrations here as DATABASE_VERSION increases.
    }

    private void seedDefaultCategories(SQLiteDatabase db) {
        long now = System.currentTimeMillis();
        insertCategoryInternal(db, new Category("cat_electrical", "Electrical", "Power, switches, lighting & wiring", "ic_bolt", 1), now);
        insertCategoryInternal(db, new Category("cat_plumbing", "Plumbing", "Leaks, taps, pipes & drainage", "ic_water_drop", 2), now);
        insertCategoryInternal(db, new Category("cat_ac", "AC & Repair", "Cooling, HVAC & appliance repairs", "ic_ac_unit", 3), now);
        insertCategoryInternal(db, new Category("cat_cleaning", "Cleaning", "Common areas, lobbies & sanitation", "ic_cleaning", 4), now);
        insertCategoryInternal(db, new Category("cat_painting", "Painting", "Walls, seepage marks & touch-ups", "ic_paint", 5), now);
        insertCategoryInternal(db, new Category("cat_handyman", "Handyman", "Doors, locks, carpentry & general fixes", "ic_wrench", 6), now);
    }

    private void seedDefaultLearningMaterials(SQLiteDatabase db) {
        long now = System.currentTimeMillis();
        LearningMaterial m1 = new LearningMaterial(
                "mat_breaker",
                "Resetting a Tripped Circuit Breaker",
                "Simple, safe steps to restore apartment power before raising a ticket.",
                "1. Turn off heavy appliances.\n2. Open the distribution panel and locate the tripped switch.\n3. Push it firmly to OFF, then back to ON.\n4. If it trips again immediately, leave it off and submit an Electrical complaint in Fixora.",
                "cat_electrical", "Electrical", LearningMaterial.TYPE_GUIDE, 3);
        m1.setFeatured(true);

        LearningMaterial m2 = new LearningMaterial(
                "mat_leak",
                "Quick Guide to Handling Water Leaks",
                "Limit water damage in minutes while waiting for the apartment plumber.",
                "1. Close the nearest shut-off valve clockwise.\n2. Place a bucket and dry towels under the leak.\n3. Keep electrical outlets and cords away from wet floors.\n4. Snap a clear photo and report it under Plumbing with High priority.",
                "cat_plumbing", "Plumbing", LearningMaterial.TYPE_CHECKLIST, 4);
        m2.setFeatured(true);

        LearningMaterial m3 = new LearningMaterial(
                "mat_ac_filter",
                "Monthly AC Filter Care Checklist",
                "Boost cooling efficiency and reduce electricity bills with routine care.",
                "1. Switch off the AC power supply.\n2. Open the front panel and gently slide out the dust filters.\n3. Rinse with lukewarm water and air dry completely.\n4. Reinsert filters and test airflow after 10 minutes.",
                "cat_ac", "AC & Repair", LearningMaterial.TYPE_CHECKLIST, 3);

        LearningMaterial m4 = new LearningMaterial(
                "mat_drain",
                "Preventing Kitchen & Bathroom Drain Clogs",
                "Everyday habits that keep apartment pipelines flowing smoothly.",
                "1. Never pour cooking oil or grease down sinks.\n2. Use mesh drain strainers in kitchens and showers.\n3. Flush drains weekly with hot water.\n4. Report slow drainage early before a full blockage forms.",
                "cat_plumbing", "Plumbing", LearningMaterial.TYPE_ARTICLE, 2);

        insertMaterialInternal(db, m1, now);
        insertMaterialInternal(db, m2, now);
        insertMaterialInternal(db, m3, now);
        insertMaterialInternal(db, m4, now);
    }

    private void insertCategoryInternal(SQLiteDatabase db, Category category, long now) {
        ContentValues cv = toCategoryValues(category);
        cv.put(Categories.CREATED_AT, now);
        db.insertWithOnConflict(Categories.TABLE, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
    }

    private void insertMaterialInternal(SQLiteDatabase db, LearningMaterial material, long now) {
        ContentValues cv = toMaterialValues(material);
        cv.put(LearningMaterials.CREATED_AT, now);
        cv.put(LearningMaterials.UPDATED_AT, now);
        db.insertWithOnConflict(LearningMaterials.TABLE, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
    }

    // -------------------- USERS --------------------

    public boolean insertUser(@NonNull User user, @NonNull String plainPassword) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = toUserValues(user);
        cv.put(Users.EMAIL, user.getEmail().trim().toLowerCase(Locale.ROOT));
        cv.put(Users.PASSWORD_HASH, PasswordHasher.hash(plainPassword));
        long rowId = db.insert(Users.TABLE, null, cv);
        return rowId != -1;
    }

    @Nullable
    public User getUserById(@NonNull String userId) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(Users.TABLE, null, Users.ID + "=?",
                new String[]{userId}, null, null, null)) {
            return c.moveToFirst() ? readUser(c) : null;
        }
    }

    @Nullable
    public User getUserByEmail(@NonNull String email) {
        SQLiteDatabase db = getReadableDatabase();
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        try (Cursor c = db.query(Users.TABLE, null, Users.EMAIL + "=?",
                new String[]{normalized}, null, null, null)) {
            return c.moveToFirst() ? readUser(c) : null;
        }
    }

    @Nullable
    public User authenticateUser(@NonNull String email, @NonNull String plainPassword) {
        SQLiteDatabase db = getReadableDatabase();
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        try (Cursor c = db.query(Users.TABLE, null, Users.EMAIL + "=?",
                new String[]{normalized}, null, null, null)) {
            if (!c.moveToFirst()) {
                return null;
            }
            String storedHash = c.getString(c.getColumnIndexOrThrow(Users.PASSWORD_HASH));
            if (!PasswordHasher.verify(plainPassword, storedHash)) {
                return null;
            }
            return readUser(c);
        }
    }

    public boolean emailExists(@NonNull String email) {
        return getUserByEmail(email) != null;
    }

    public boolean updateUser(@NonNull User user) {
        SQLiteDatabase db = getWritableDatabase();
        user.setUpdatedAt(System.currentTimeMillis());
        ContentValues cv = toUserValues(user);
        cv.remove(Users.PASSWORD_HASH);
        int rows = db.update(Users.TABLE, cv, Users.ID + "=?", new String[]{user.getId()});
        return rows > 0;
    }

    @NonNull
    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(Users.TABLE, null, null, null, null, null,
                Users.CREATED_AT + " DESC")) {
            while (c.moveToNext()) {
                list.add(readUser(c));
            }
        }
        return list;
    }

    // -------------------- CATEGORIES --------------------

    public boolean insertCategory(@NonNull Category category) {
        SQLiteDatabase db = getWritableDatabase();
        long rowId = db.insertWithOnConflict(
                Categories.TABLE, null, toCategoryValues(category), SQLiteDatabase.CONFLICT_REPLACE);
        return rowId != -1;
    }

    @NonNull
    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(Categories.TABLE, null, Categories.ACTIVE + "=1",
                null, null, null, Categories.DISPLAY_ORDER + " ASC")) {
            while (c.moveToNext()) {
                list.add(readCategory(c));
            }
        }
        return list;
    }

    @Nullable
    public Category getCategoryById(@NonNull String categoryId) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(Categories.TABLE, null, Categories.ID + "=?",
                new String[]{categoryId}, null, null, null)) {
            return c.moveToFirst() ? readCategory(c) : null;
        }
    }

    // -------------------- COMPLAINTS --------------------

    public boolean insertComplaint(@NonNull Complaint complaint) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            long rowId = db.insert(Complaints.TABLE, null, toComplaintValues(complaint));
            if (rowId == -1) {
                return false;
            }
            db.execSQL("UPDATE " + Categories.TABLE + " SET " + Categories.COMPLAINT_COUNT
                    + " = " + Categories.COMPLAINT_COUNT + " + 1 WHERE " + Categories.ID + " = ?",
                    new Object[]{complaint.getCategoryId()});
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    @Nullable
    public Complaint getComplaintById(@NonNull String id) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(Complaints.TABLE, null, Complaints.ID + "=?",
                new String[]{id}, null, null, null)) {
            return c.moveToFirst() ? readComplaint(c) : null;
        }
    }

    @NonNull
    public List<Complaint> getComplaintsByUser(@NonNull String userId) {
        return queryComplaints(Complaints.USER_ID + "=?", new String[]{userId});
    }

    @NonNull
    public List<Complaint> getComplaintsByStatus(@NonNull String status) {
        return queryComplaints(Complaints.STATUS + "=?", new String[]{status});
    }

    @NonNull
    public List<Complaint> getAllComplaints() {
        return queryComplaints(null, null);
    }

    @NonNull
    private List<Complaint> queryComplaints(@Nullable String selection, @Nullable String[] args) {
        List<Complaint> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(Complaints.TABLE, null, selection, args,
                null, null, Complaints.CREATED_AT + " DESC")) {
            while (c.moveToNext()) {
                list.add(readComplaint(c));
            }
        }
        return list;
    }

    public boolean updateComplaint(@NonNull Complaint complaint) {
        SQLiteDatabase db = getWritableDatabase();
        complaint.setUpdatedAt(System.currentTimeMillis());
        int rows = db.update(Complaints.TABLE, toComplaintValues(complaint),
                Complaints.ID + "=?", new String[]{complaint.getId()});
        return rows > 0;
    }

    public boolean updateComplaintStatus(
            @NonNull String complaintId,
            @NonNull String newStatus,
            @Nullable String resolutionNote) {
        SQLiteDatabase db = getWritableDatabase();
        long now = System.currentTimeMillis();
        ContentValues cv = new ContentValues();
        cv.put(Complaints.STATUS, newStatus);
        cv.put(Complaints.UPDATED_AT, now);
        if (resolutionNote != null) {
            cv.put(Complaints.RESOLUTION_NOTE, resolutionNote);
        }
        if (Complaint.STATUS_RESOLVED.equalsIgnoreCase(newStatus)) {
            cv.put(Complaints.RESOLVED_AT, now);
        }
        return db.update(Complaints.TABLE, cv, Complaints.ID + "=?", new String[]{complaintId}) > 0;
    }

    public boolean deleteComplaint(@NonNull String complaintId) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(Complaints.TABLE, Complaints.ID + "=?", new String[]{complaintId}) > 0;
    }

    // -------------------- LEARNING MATERIALS --------------------

    public boolean insertLearningMaterial(@NonNull LearningMaterial material) {
        SQLiteDatabase db = getWritableDatabase();
        long rowId = db.insertWithOnConflict(
                LearningMaterials.TABLE, null, toMaterialValues(material), SQLiteDatabase.CONFLICT_REPLACE);
        return rowId != -1;
    }

    @NonNull
    public List<LearningMaterial> getAllLearningMaterials() {
        return queryMaterials(LearningMaterials.PUBLISHED + "=1", null);
    }

    @NonNull
    public List<LearningMaterial> getFeaturedLearningMaterials() {
        return queryMaterials(
                LearningMaterials.PUBLISHED + "=1 AND " + LearningMaterials.FEATURED + "=1", null);
    }

    @NonNull
    public List<LearningMaterial> getLearningMaterialsByCategory(@NonNull String categoryId) {
        return queryMaterials(
                LearningMaterials.PUBLISHED + "=1 AND " + LearningMaterials.CATEGORY_ID + "=?",
                new String[]{categoryId});
    }

    @NonNull
    public List<LearningMaterial> searchLearningMaterials(@NonNull String query) {
        String pattern = "%" + query.trim() + "%";
        return queryMaterials(
                LearningMaterials.PUBLISHED + "=1 AND ("
                        + LearningMaterials.TITLE + " LIKE ? OR "
                        + LearningMaterials.SUMMARY + " LIKE ? OR "
                        + LearningMaterials.CATEGORY_NAME + " LIKE ?)",
                new String[]{pattern, pattern, pattern});
    }

    @Nullable
    public LearningMaterial getLearningMaterialById(@NonNull String id) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(LearningMaterials.TABLE, null, LearningMaterials.ID + "=?",
                new String[]{id}, null, null, null)) {
            return c.moveToFirst() ? readMaterial(c) : null;
        }
    }

    public void incrementMaterialViewCount(@NonNull String materialId) {
        SQLiteDatabase db = getWritableDatabase();
        db.execSQL("UPDATE " + LearningMaterials.TABLE + " SET " + LearningMaterials.VIEW_COUNT
                + " = " + LearningMaterials.VIEW_COUNT + " + 1 WHERE " + LearningMaterials.ID + " = ?",
                new Object[]{materialId});
    }

    public boolean deleteLearningMaterial(@NonNull String materialId) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(LearningMaterials.TABLE, LearningMaterials.ID + "=?", new String[]{materialId}) > 0;
    }

    @NonNull
    private List<LearningMaterial> queryMaterials(@Nullable String selection, @Nullable String[] args) {
        List<LearningMaterial> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(LearningMaterials.TABLE, null, selection, args,
                null, null, LearningMaterials.CREATED_AT + " DESC")) {
            while (c.moveToNext()) {
                list.add(readMaterial(c));
            }
        }
        return list;
    }

    // -------------------- SAVED MATERIALS --------------------

    public boolean saveMaterial(@NonNull SavedMaterial saved) {
        SQLiteDatabase db = getWritableDatabase();
        long rowId = db.insertWithOnConflict(
                SavedMaterials.TABLE, null, toSavedValues(saved), SQLiteDatabase.CONFLICT_REPLACE);
        return rowId != -1;
    }

    @NonNull
    public List<SavedMaterial> getSavedMaterialsByUser(@NonNull String userId) {
        List<SavedMaterial> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(SavedMaterials.TABLE, null, SavedMaterials.USER_ID + "=?",
                new String[]{userId}, null, null, SavedMaterials.SAVED_AT + " DESC")) {
            while (c.moveToNext()) {
                list.add(readSavedMaterial(c));
            }
        }
        return list;
    }

    public boolean isMaterialSaved(@NonNull String userId, @NonNull String materialId) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(SavedMaterials.TABLE, new String[]{SavedMaterials.ID},
                SavedMaterials.USER_ID + "=? AND " + SavedMaterials.MATERIAL_ID + "=?",
                new String[]{userId, materialId}, null, null, null)) {
            return c.moveToFirst();
        }
    }

    public boolean updateSavedMaterialNote(
            @NonNull String userId,
            @NonNull String materialId,
            @NonNull String note) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(SavedMaterials.PERSONAL_NOTE, note);
        return db.update(SavedMaterials.TABLE, cv,
                SavedMaterials.USER_ID + "=? AND " + SavedMaterials.MATERIAL_ID + "=?",
                new String[]{userId, materialId}) > 0;
    }

    public boolean removeSavedMaterial(@NonNull String userId, @NonNull String materialId) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(SavedMaterials.TABLE,
                SavedMaterials.USER_ID + "=? AND " + SavedMaterials.MATERIAL_ID + "=?",
                new String[]{userId, materialId}) > 0;
    }

    // -------------------- MAPPERS --------------------

    private ContentValues toUserValues(User u) {
        ContentValues cv = new ContentValues();
        cv.put(Users.ID, u.getId());
        cv.put(Users.FULL_NAME, u.getFullName());
        cv.put(Users.EMAIL, u.getEmail().trim().toLowerCase(Locale.ROOT));
        cv.put(Users.PHONE, u.getPhone());
        cv.put(Users.ADDRESS, u.getAddress());
        cv.put(Users.ROLE, u.getRole());
        cv.put(Users.PROFILE_IMAGE_URL, u.getProfileImageUrl());
        cv.put(Users.ACTIVE, u.isActive() ? 1 : 0);
        cv.put(Users.CREATED_AT, u.getCreatedAt());
        cv.put(Users.UPDATED_AT, u.getUpdatedAt());
        return cv;
    }

    private User readUser(Cursor c) {
        User u = new User();
        u.setId(c.getString(c.getColumnIndexOrThrow(Users.ID)));
        u.setFullName(c.getString(c.getColumnIndexOrThrow(Users.FULL_NAME)));
        u.setEmail(c.getString(c.getColumnIndexOrThrow(Users.EMAIL)));
        u.setPhone(c.getString(c.getColumnIndexOrThrow(Users.PHONE)));
        u.setAddress(c.getString(c.getColumnIndexOrThrow(Users.ADDRESS)));
        u.setRole(c.getString(c.getColumnIndexOrThrow(Users.ROLE)));
        u.setProfileImageUrl(c.getString(c.getColumnIndexOrThrow(Users.PROFILE_IMAGE_URL)));
        u.setActive(c.getInt(c.getColumnIndexOrThrow(Users.ACTIVE)) == 1);
        u.setCreatedAt(c.getLong(c.getColumnIndexOrThrow(Users.CREATED_AT)));
        u.setUpdatedAt(c.getLong(c.getColumnIndexOrThrow(Users.UPDATED_AT)));
        return u;
    }

    private ContentValues toCategoryValues(Category cat) {
        ContentValues cv = new ContentValues();
        cv.put(Categories.ID, cat.getId());
        cv.put(Categories.NAME, cat.getName());
        cv.put(Categories.DESCRIPTION, cat.getDescription());
        cv.put(Categories.ICON_NAME, cat.getIconName());
        cv.put(Categories.DISPLAY_ORDER, cat.getDisplayOrder());
        cv.put(Categories.ACTIVE, cat.isActive() ? 1 : 0);
        cv.put(Categories.COMPLAINT_COUNT, cat.getComplaintCount());
        cv.put(Categories.CREATED_AT, cat.getCreatedAt());
        return cv;
    }

    private Category readCategory(Cursor c) {
        Category cat = new Category();
        cat.setId(c.getString(c.getColumnIndexOrThrow(Categories.ID)));
        cat.setName(c.getString(c.getColumnIndexOrThrow(Categories.NAME)));
        cat.setDescription(c.getString(c.getColumnIndexOrThrow(Categories.DESCRIPTION)));
        cat.setIconName(c.getString(c.getColumnIndexOrThrow(Categories.ICON_NAME)));
        cat.setDisplayOrder(c.getInt(c.getColumnIndexOrThrow(Categories.DISPLAY_ORDER)));
        cat.setActive(c.getInt(c.getColumnIndexOrThrow(Categories.ACTIVE)) == 1);
        cat.setComplaintCount(c.getInt(c.getColumnIndexOrThrow(Categories.COMPLAINT_COUNT)));
        cat.setCreatedAt(c.getLong(c.getColumnIndexOrThrow(Categories.CREATED_AT)));
        return cat;
    }

    private ContentValues toComplaintValues(Complaint cmp) {
        ContentValues cv = new ContentValues();
        cv.put(Complaints.ID, cmp.getId());
        cv.put(Complaints.USER_ID, cmp.getUserId());
        cv.put(Complaints.USER_NAME, cmp.getUserName());
        cv.put(Complaints.CATEGORY_ID, cmp.getCategoryId());
        cv.put(Complaints.CATEGORY_NAME, cmp.getCategoryName());
        cv.put(Complaints.TITLE, cmp.getTitle());
        cv.put(Complaints.DESCRIPTION, cmp.getDescription());
        cv.put(Complaints.LOCATION, cmp.getLocation());
        cv.put(Complaints.IMAGE_URL, cmp.getImageUrl());
        cv.put(Complaints.PRIORITY, cmp.getPriority());
        cv.put(Complaints.STATUS, cmp.getStatus());
        cv.put(Complaints.ASSIGNED_TO_ID, cmp.getAssignedToId());
        cv.put(Complaints.ASSIGNED_TO_NAME, cmp.getAssignedToName());
        cv.put(Complaints.RESOLUTION_NOTE, cmp.getResolutionNote());
        cv.put(Complaints.CREATED_AT, cmp.getCreatedAt());
        cv.put(Complaints.UPDATED_AT, cmp.getUpdatedAt());
        cv.put(Complaints.RESOLVED_AT, cmp.getResolvedAt());
        return cv;
    }

    private Complaint readComplaint(Cursor c) {
        Complaint cmp = new Complaint();
        cmp.setId(c.getString(c.getColumnIndexOrThrow(Complaints.ID)));
        cmp.setUserId(c.getString(c.getColumnIndexOrThrow(Complaints.USER_ID)));
        cmp.setUserName(c.getString(c.getColumnIndexOrThrow(Complaints.USER_NAME)));
        cmp.setCategoryId(c.getString(c.getColumnIndexOrThrow(Complaints.CATEGORY_ID)));
        cmp.setCategoryName(c.getString(c.getColumnIndexOrThrow(Complaints.CATEGORY_NAME)));
        cmp.setTitle(c.getString(c.getColumnIndexOrThrow(Complaints.TITLE)));
        cmp.setDescription(c.getString(c.getColumnIndexOrThrow(Complaints.DESCRIPTION)));
        cmp.setLocation(c.getString(c.getColumnIndexOrThrow(Complaints.LOCATION)));
        cmp.setImageUrl(c.getString(c.getColumnIndexOrThrow(Complaints.IMAGE_URL)));
        cmp.setPriority(c.getString(c.getColumnIndexOrThrow(Complaints.PRIORITY)));
        cmp.setStatus(c.getString(c.getColumnIndexOrThrow(Complaints.STATUS)));
        cmp.setAssignedToId(c.getString(c.getColumnIndexOrThrow(Complaints.ASSIGNED_TO_ID)));
        cmp.setAssignedToName(c.getString(c.getColumnIndexOrThrow(Complaints.ASSIGNED_TO_NAME)));
        cmp.setResolutionNote(c.getString(c.getColumnIndexOrThrow(Complaints.RESOLUTION_NOTE)));
        cmp.setCreatedAt(c.getLong(c.getColumnIndexOrThrow(Complaints.CREATED_AT)));
        cmp.setUpdatedAt(c.getLong(c.getColumnIndexOrThrow(Complaints.UPDATED_AT)));
        cmp.setResolvedAt(c.getLong(c.getColumnIndexOrThrow(Complaints.RESOLVED_AT)));
        return cmp;
    }

    private ContentValues toMaterialValues(LearningMaterial m) {
        ContentValues cv = new ContentValues();
        cv.put(LearningMaterials.ID, m.getId());
        cv.put(LearningMaterials.TITLE, m.getTitle());
        cv.put(LearningMaterials.SUMMARY, m.getSummary());
        cv.put(LearningMaterials.CONTENT, m.getContent());
        cv.put(LearningMaterials.CATEGORY_ID, m.getCategoryId());
        cv.put(LearningMaterials.CATEGORY_NAME, m.getCategoryName());
        cv.put(LearningMaterials.MATERIAL_TYPE, m.getMaterialType());
        cv.put(LearningMaterials.THUMBNAIL_URL, m.getThumbnailUrl());
        cv.put(LearningMaterials.RESOURCE_URL, m.getResourceUrl());
        cv.put(LearningMaterials.AUTHOR_NAME, m.getAuthorName());
        cv.put(LearningMaterials.READ_TIME_MINUTES, m.getReadTimeMinutes());
        cv.put(LearningMaterials.FEATURED, m.isFeatured() ? 1 : 0);
        cv.put(LearningMaterials.PUBLISHED, m.isPublished() ? 1 : 0);
        cv.put(LearningMaterials.VIEW_COUNT, m.getViewCount());
        cv.put(LearningMaterials.CREATED_AT, m.getCreatedAt());
        cv.put(LearningMaterials.UPDATED_AT, m.getUpdatedAt());
        return cv;
    }

    private LearningMaterial readMaterial(Cursor c) {
        LearningMaterial m = new LearningMaterial();
        m.setId(c.getString(c.getColumnIndexOrThrow(LearningMaterials.ID)));
        m.setTitle(c.getString(c.getColumnIndexOrThrow(LearningMaterials.TITLE)));
        m.setSummary(c.getString(c.getColumnIndexOrThrow(LearningMaterials.SUMMARY)));
        m.setContent(c.getString(c.getColumnIndexOrThrow(LearningMaterials.CONTENT)));
        m.setCategoryId(c.getString(c.getColumnIndexOrThrow(LearningMaterials.CATEGORY_ID)));
        m.setCategoryName(c.getString(c.getColumnIndexOrThrow(LearningMaterials.CATEGORY_NAME)));
        m.setMaterialType(c.getString(c.getColumnIndexOrThrow(LearningMaterials.MATERIAL_TYPE)));
        m.setThumbnailUrl(c.getString(c.getColumnIndexOrThrow(LearningMaterials.THUMBNAIL_URL)));
        m.setResourceUrl(c.getString(c.getColumnIndexOrThrow(LearningMaterials.RESOURCE_URL)));
        m.setAuthorName(c.getString(c.getColumnIndexOrThrow(LearningMaterials.AUTHOR_NAME)));
        m.setReadTimeMinutes(c.getInt(c.getColumnIndexOrThrow(LearningMaterials.READ_TIME_MINUTES)));
        m.setFeatured(c.getInt(c.getColumnIndexOrThrow(LearningMaterials.FEATURED)) == 1);
        m.setPublished(c.getInt(c.getColumnIndexOrThrow(LearningMaterials.PUBLISHED)) == 1);
        m.setViewCount(c.getInt(c.getColumnIndexOrThrow(LearningMaterials.VIEW_COUNT)));
        m.setCreatedAt(c.getLong(c.getColumnIndexOrThrow(LearningMaterials.CREATED_AT)));
        m.setUpdatedAt(c.getLong(c.getColumnIndexOrThrow(LearningMaterials.UPDATED_AT)));
        return m;
    }

    private ContentValues toSavedValues(SavedMaterial s) {
        ContentValues cv = new ContentValues();
        cv.put(SavedMaterials.ID, s.getId());
        cv.put(SavedMaterials.USER_ID, s.getUserId());
        cv.put(SavedMaterials.MATERIAL_ID, s.getMaterialId());
        cv.put(SavedMaterials.MATERIAL_TITLE, s.getMaterialTitle());
        cv.put(SavedMaterials.MATERIAL_SUMMARY, s.getMaterialSummary());
        cv.put(SavedMaterials.CATEGORY_NAME, s.getCategoryName());
        cv.put(SavedMaterials.MATERIAL_TYPE, s.getMaterialType());
        cv.put(SavedMaterials.THUMBNAIL_URL, s.getThumbnailUrl());
        cv.put(SavedMaterials.PERSONAL_NOTE, s.getPersonalNote());
        cv.put(SavedMaterials.SAVED_AT, s.getSavedAt());
        return cv;
    }

    private SavedMaterial readSavedMaterial(Cursor c) {
        SavedMaterial s = new SavedMaterial();
        s.setId(c.getString(c.getColumnIndexOrThrow(SavedMaterials.ID)));
        s.setUserId(c.getString(c.getColumnIndexOrThrow(SavedMaterials.USER_ID)));
        s.setMaterialId(c.getString(c.getColumnIndexOrThrow(SavedMaterials.MATERIAL_ID)));
        s.setMaterialTitle(c.getString(c.getColumnIndexOrThrow(SavedMaterials.MATERIAL_TITLE)));
        s.setMaterialSummary(c.getString(c.getColumnIndexOrThrow(SavedMaterials.MATERIAL_SUMMARY)));
        s.setCategoryName(c.getString(c.getColumnIndexOrThrow(SavedMaterials.CATEGORY_NAME)));
        s.setMaterialType(c.getString(c.getColumnIndexOrThrow(SavedMaterials.MATERIAL_TYPE)));
        s.setThumbnailUrl(c.getString(c.getColumnIndexOrThrow(SavedMaterials.THUMBNAIL_URL)));
        s.setPersonalNote(c.getString(c.getColumnIndexOrThrow(SavedMaterials.PERSONAL_NOTE)));
        s.setSavedAt(c.getLong(c.getColumnIndexOrThrow(SavedMaterials.SAVED_AT)));
        return s;
    }
}
