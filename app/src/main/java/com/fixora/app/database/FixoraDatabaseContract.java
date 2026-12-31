package com.fixora.app.database;

public final class FixoraDatabaseContract {

    public static final String DATABASE_NAME = "fixora.db";
    public static final int DATABASE_VERSION = 2;

    private FixoraDatabaseContract() {
    }

    public static final class Users {
        public static final String TABLE = "users";
        public static final String ID = "id";
        public static final String FULL_NAME = "full_name";
        public static final String EMAIL = "email";
        public static final String PHONE = "phone";
        public static final String ADDRESS = "address";
        public static final String APARTMENT_NAME = "apartment_name";
        public static final String FLAT_NUMBER = "flat_number";
        public static final String ROLE = "role";
        public static final String PROFILE_IMAGE_URL = "profile_image_url";
        public static final String PASSWORD_HASH = "password_hash";
        public static final String ACTIVE = "active";
        public static final String CREATED_AT = "created_at";
        public static final String UPDATED_AT = "updated_at";

        public static final String CREATE_TABLE =
                "CREATE TABLE " + TABLE + " ("
                        + ID + " TEXT PRIMARY KEY, "
                        + FULL_NAME + " TEXT NOT NULL, "
                        + EMAIL + " TEXT NOT NULL UNIQUE, "
                        + PHONE + " TEXT DEFAULT '', "
                        + ADDRESS + " TEXT DEFAULT '', "
                        + APARTMENT_NAME + " TEXT DEFAULT '', "
                        + FLAT_NUMBER + " TEXT DEFAULT '', "
                        + ROLE + " TEXT NOT NULL DEFAULT 'USER', "
                        + PROFILE_IMAGE_URL + " TEXT DEFAULT '', "
                        + PASSWORD_HASH + " TEXT NOT NULL DEFAULT '', "
                        + ACTIVE + " INTEGER NOT NULL DEFAULT 1, "
                        + CREATED_AT + " INTEGER NOT NULL, "
                        + UPDATED_AT + " INTEGER NOT NULL"
                        + ")";

        private Users() {
        }
    }

    public static final class Categories {
        public static final String TABLE = "categories";
        public static final String ID = "id";
        public static final String NAME = "name";
        public static final String DESCRIPTION = "description";
        public static final String ICON_NAME = "icon_name";
        public static final String DISPLAY_ORDER = "display_order";
        public static final String ACTIVE = "active";
        public static final String COMPLAINT_COUNT = "complaint_count";
        public static final String CREATED_AT = "created_at";

        public static final String CREATE_TABLE =
                "CREATE TABLE " + TABLE + " ("
                        + ID + " TEXT PRIMARY KEY, "
                        + NAME + " TEXT NOT NULL UNIQUE, "
                        + DESCRIPTION + " TEXT DEFAULT '', "
                        + ICON_NAME + " TEXT NOT NULL DEFAULT 'ic_wrench', "
                        + DISPLAY_ORDER + " INTEGER NOT NULL DEFAULT 0, "
                        + ACTIVE + " INTEGER NOT NULL DEFAULT 1, "
                        + COMPLAINT_COUNT + " INTEGER NOT NULL DEFAULT 0, "
                        + CREATED_AT + " INTEGER NOT NULL"
                        + ")";

        private Categories() {
        }
    }

    public static final class Complaints {
        public static final String TABLE = "complaints";
        public static final String ID = "id";
        public static final String USER_ID = "user_id";
        public static final String USER_NAME = "user_name";
        public static final String CATEGORY_ID = "category_id";
        public static final String CATEGORY_NAME = "category_name";
        public static final String TITLE = "title";
        public static final String DESCRIPTION = "description";
        public static final String LOCATION = "location";
        public static final String IMAGE_URL = "image_url";
        public static final String PRIORITY = "priority";
        public static final String STATUS = "status";
        public static final String ASSIGNED_TO_ID = "assigned_to_id";
        public static final String ASSIGNED_TO_NAME = "assigned_to_name";
        public static final String RESOLUTION_NOTE = "resolution_note";
        public static final String CREATED_AT = "created_at";
        public static final String UPDATED_AT = "updated_at";
        public static final String RESOLVED_AT = "resolved_at";

        public static final String CREATE_TABLE =
                "CREATE TABLE " + TABLE + " ("
                        + ID + " TEXT PRIMARY KEY, "
                        + USER_ID + " TEXT NOT NULL, "
                        + USER_NAME + " TEXT DEFAULT '', "
                        + CATEGORY_ID + " TEXT NOT NULL, "
                        + CATEGORY_NAME + " TEXT DEFAULT '', "
                        + TITLE + " TEXT NOT NULL, "
                        + DESCRIPTION + " TEXT NOT NULL, "
                        + LOCATION + " TEXT DEFAULT '', "
                        + IMAGE_URL + " TEXT DEFAULT '', "
                        + PRIORITY + " TEXT NOT NULL DEFAULT 'MEDIUM', "
                        + STATUS + " TEXT NOT NULL DEFAULT 'PENDING', "
                        + ASSIGNED_TO_ID + " TEXT DEFAULT '', "
                        + ASSIGNED_TO_NAME + " TEXT DEFAULT '', "
                        + RESOLUTION_NOTE + " TEXT DEFAULT '', "
                        + CREATED_AT + " INTEGER NOT NULL, "
                        + UPDATED_AT + " INTEGER NOT NULL, "
                        + RESOLVED_AT + " INTEGER NOT NULL DEFAULT 0, "
                        + "FOREIGN KEY(" + USER_ID + ") REFERENCES " + Users.TABLE + "(" + Users.ID + ") ON DELETE CASCADE, "
                        + "FOREIGN KEY(" + CATEGORY_ID + ") REFERENCES " + Categories.TABLE + "(" + Categories.ID + ")"
                        + ")";

        public static final String CREATE_IDX_USER =
                "CREATE INDEX idx_complaints_user ON " + TABLE + "(" + USER_ID + ")";
        public static final String CREATE_IDX_STATUS =
                "CREATE INDEX idx_complaints_status ON " + TABLE + "(" + STATUS + ")";
        public static final String CREATE_IDX_CATEGORY =
                "CREATE INDEX idx_complaints_category ON " + TABLE + "(" + CATEGORY_ID + ")";

        private Complaints() {
        }
    }

    public static final class LearningMaterials {
        public static final String TABLE = "learning_materials";
        public static final String ID = "id";
        public static final String TITLE = "title";
        public static final String SUMMARY = "summary";
        public static final String CONTENT = "content";
        public static final String CATEGORY_ID = "category_id";
        public static final String CATEGORY_NAME = "category_name";
        public static final String MATERIAL_TYPE = "material_type";
        public static final String THUMBNAIL_URL = "thumbnail_url";
        public static final String RESOURCE_URL = "resource_url";
        public static final String AUTHOR_NAME = "author_name";
        public static final String READ_TIME_MINUTES = "read_time_minutes";
        public static final String FEATURED = "featured";
        public static final String PUBLISHED = "published";
        public static final String VIEW_COUNT = "view_count";
        public static final String CREATED_AT = "created_at";
        public static final String UPDATED_AT = "updated_at";

        public static final String CREATE_TABLE =
                "CREATE TABLE " + TABLE + " ("
                        + ID + " TEXT PRIMARY KEY, "
                        + TITLE + " TEXT NOT NULL, "
                        + SUMMARY + " TEXT DEFAULT '', "
                        + CONTENT + " TEXT NOT NULL, "
                        + CATEGORY_ID + " TEXT DEFAULT '', "
                        + CATEGORY_NAME + " TEXT DEFAULT '', "
                        + MATERIAL_TYPE + " TEXT NOT NULL DEFAULT 'GUIDE', "
                        + THUMBNAIL_URL + " TEXT DEFAULT '', "
                        + RESOURCE_URL + " TEXT DEFAULT '', "
                        + AUTHOR_NAME + " TEXT DEFAULT 'Fixora Team', "
                        + READ_TIME_MINUTES + " INTEGER NOT NULL DEFAULT 3, "
                        + FEATURED + " INTEGER NOT NULL DEFAULT 0, "
                        + PUBLISHED + " INTEGER NOT NULL DEFAULT 1, "
                        + VIEW_COUNT + " INTEGER NOT NULL DEFAULT 0, "
                        + CREATED_AT + " INTEGER NOT NULL, "
                        + UPDATED_AT + " INTEGER NOT NULL"
                        + ")";

        public static final String CREATE_IDX_CATEGORY =
                "CREATE INDEX idx_materials_category ON " + TABLE + "(" + CATEGORY_ID + ")";

        private LearningMaterials() {
        }
    }

    public static final class SavedMaterials {
        public static final String TABLE = "saved_materials";
        public static final String ID = "id";
        public static final String USER_ID = "user_id";
        public static final String MATERIAL_ID = "material_id";
        public static final String MATERIAL_TITLE = "material_title";
        public static final String MATERIAL_SUMMARY = "material_summary";
        public static final String CATEGORY_NAME = "category_name";
        public static final String MATERIAL_TYPE = "material_type";
        public static final String THUMBNAIL_URL = "thumbnail_url";
        public static final String PERSONAL_NOTE = "personal_note";
        public static final String SAVED_AT = "saved_at";

        public static final String CREATE_TABLE =
                "CREATE TABLE " + TABLE + " ("
                        + ID + " TEXT PRIMARY KEY, "
                        + USER_ID + " TEXT NOT NULL, "
                        + MATERIAL_ID + " TEXT NOT NULL, "
                        + MATERIAL_TITLE + " TEXT NOT NULL, "
                        + MATERIAL_SUMMARY + " TEXT DEFAULT '', "
                        + CATEGORY_NAME + " TEXT DEFAULT '', "
                        + MATERIAL_TYPE + " TEXT NOT NULL DEFAULT 'GUIDE', "
                        + THUMBNAIL_URL + " TEXT DEFAULT '', "
                        + PERSONAL_NOTE + " TEXT DEFAULT '', "
                        + SAVED_AT + " INTEGER NOT NULL, "
                        + "UNIQUE(" + USER_ID + ", " + MATERIAL_ID + "), "
                        + "FOREIGN KEY(" + USER_ID + ") REFERENCES " + Users.TABLE + "(" + Users.ID + ") ON DELETE CASCADE, "
                        + "FOREIGN KEY(" + MATERIAL_ID + ") REFERENCES " + LearningMaterials.TABLE + "(" + LearningMaterials.ID + ") ON DELETE CASCADE"
                        + ")";

        public static final String CREATE_IDX_USER =
                "CREATE INDEX idx_saved_user ON " + TABLE + "(" + USER_ID + ")";

        private SavedMaterials() {
        }
    }
}
