package com.fixora.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import androidx.annotation.NonNull;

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
import java.util.concurrent.TimeUnit;

/**
 * Seeds idempotent demo content (users, apartment categories, complaints,
 * educational materials, and saved bookmarks) for local testing and showcases.
 * Demo passwords below are strictly for local prototype testing.
 */
public final class SampleDataSeeder {

    public static final String DEMO_RESIDENT_ID = "user_demo_1";
    public static final String DEMO_RESIDENT_EMAIL = "arjun@fixora.app";
    public static final String DEMO_TECH_ID = "user_tech_1";
    public static final String DEMO_ADMIN_ID = "user_admin_1";

    private SampleDataSeeder() {
    }

    public static void seedIfNeeded(@NonNull Context context) {
        FixoraDatabaseHelper helper = FixoraDatabaseHelper.getInstance(context);
        SQLiteDatabase db = helper.getWritableDatabase();
        seedDatabase(db);
    }

    static void seedDatabase(@NonNull SQLiteDatabase db) {
        long now = System.currentTimeMillis();
        db.beginTransaction();
        try {
            for (Category category : buildSampleCategories(now)) {
                insertCategoryIgnore(db, category);
            }
            for (UserSeed seed : buildSampleUsers(now)) {
                insertUserIgnore(db, seed.user, seed.plainPassword);
            }
            for (Complaint complaint : buildSampleComplaints(now)) {
                insertComplaintIgnore(db, complaint);
            }
            List<LearningMaterial> materials = buildSampleMaterials(now);
            for (LearningMaterial material : materials) {
                insertMaterialIgnore(db, material);
            }
            for (SavedMaterial saved : buildSampleSavedMaterials(materials, now)) {
                insertSavedIgnore(db, saved);
            }
            recomputeCategoryCounts(db);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    @NonNull
    public static List<Category> buildSampleCategories(long now) {
        List<Category> list = new ArrayList<>();
        list.add(new Category("cat_electrical", "Electrical", "Power, switches, lighting & wiring", "ic_bolt", 1));
        list.add(new Category("cat_plumbing", "Plumbing", "Leaks, taps, pipes & drainage", "ic_water_drop", 2));
        list.add(new Category("cat_ac", "AC & HVAC", "Cooling, vents & appliance repairs", "ic_ac_unit", 3));
        list.add(new Category("cat_cleaning", "Cleaning", "Lobbies, corridors & sanitation", "ic_cleaning", 4));
        list.add(new Category("cat_painting", "Painting & Seepage", "Walls, damp patches & touch-ups", "ic_paint", 5));
        list.add(new Category("cat_handyman", "Carpentry & Locks", "Doors, latches, cabinets & fixes", "ic_wrench", 6));
        list.add(new Category("cat_security", "Security & Gates", "Intercoms, cameras & entry gates", "ic_shield", 7));
        list.add(new Category("cat_common", "Common Area", "Garden, parking & shared spaces", "ic_location", 8));
        for (Category c : list) {
            c.setCreatedAt(now);
        }
        return list;
    }

    @NonNull
    public static List<User> buildSampleUserProfiles(long now) {
        List<User> profiles = new ArrayList<>();
        for (UserSeed seed : buildSampleUsers(now)) {
            profiles.add(seed.user);
        }
        return profiles;
    }

    private static List<UserSeed> buildSampleUsers(long now) {
        List<UserSeed> list = new ArrayList<>();

        User resident1 = new User(DEMO_RESIDENT_ID, "Arjun Kumar", DEMO_RESIDENT_EMAIL,
                "+91 98765 43210", "Block A, Flat 204", User.ROLE_USER);
        resident1.setCreatedAt(now - TimeUnit.DAYS.toMillis(30));
        resident1.setUpdatedAt(resident1.getCreatedAt());
        list.add(new UserSeed(resident1, "Fixora123"));

        User resident2 = new User("user_demo_2", "Priya Sharma", "priya@fixora.app",
                "+91 98450 11223", "Block B, Flat 502", User.ROLE_USER);
        resident2.setCreatedAt(now - TimeUnit.DAYS.toMillis(20));
        resident2.setUpdatedAt(resident2.getCreatedAt());
        list.add(new UserSeed(resident2, "Fixora123"));

        User tech = new User(DEMO_TECH_ID, "Karthik Raj", "karthik@fixora.app",
                "+91 90031 77889", "Maintenance Office, Block A", User.ROLE_TECHNICIAN);
        tech.setCreatedAt(now - TimeUnit.DAYS.toMillis(45));
        tech.setUpdatedAt(tech.getCreatedAt());
        list.add(new UserSeed(tech, "Tech1234"));

        User admin = new User(DEMO_ADMIN_ID, "Society Admin", "admin@fixora.app",
                "+91 98110 00999", "Association Office, Ground Floor", User.ROLE_ADMIN);
        admin.setCreatedAt(now - TimeUnit.DAYS.toMillis(60));
        admin.setUpdatedAt(admin.getCreatedAt());
        list.add(new UserSeed(admin, "Admin123"));

        return list;
    }

    @NonNull
    public static List<Complaint> buildSampleComplaints(long now) {
        List<Complaint> list = new ArrayList<>();

        Complaint c1 = new Complaint("cmp_1", DEMO_RESIDENT_ID, "cat_plumbing", "Plumbing",
                "Kitchen sink pipe leak",
                "Steady drip under the kitchen sink cabinet whenever the tap runs for more than a minute.",
                "Block A, Flat 204", Complaint.PRIORITY_HIGH);
        c1.setUserName("Arjun Kumar");
        c1.setAssignedToId(DEMO_TECH_ID);
        c1.setAssignedToName("Karthik Raj");
        c1.setStatus(Complaint.STATUS_IN_PROGRESS);
        c1.setResolutionNote("Technician scheduled with replacement seal washer.");
        c1.setCreatedAt(now - TimeUnit.HOURS.toMillis(5));
        c1.setUpdatedAt(now - TimeUnit.HOURS.toMillis(2));
        list.add(c1);

        Complaint c2 = new Complaint("cmp_2", DEMO_RESIDENT_ID, "cat_electrical", "Electrical",
                "Corridor LED light flickering",
                "The second-floor hallway light outside Flat 204 flickers continuously after 7 PM.",
                "Block A, Floor 2 Corridor", Complaint.PRIORITY_MEDIUM);
        c2.setUserName("Arjun Kumar");
        c2.setCreatedAt(now - TimeUnit.DAYS.toMillis(1));
        c2.setUpdatedAt(c2.getCreatedAt());
        list.add(c2);

        Complaint c3 = new Complaint("cmp_3", "user_demo_2", "cat_ac", "AC & HVAC",
                "Living room AC not cooling",
                "Split AC fan runs normally but air stays warm even at 20°C setting.",
                "Block B, Flat 502", Complaint.PRIORITY_HIGH);
        c3.setUserName("Priya Sharma");
        c3.setAssignedToId(DEMO_TECH_ID);
        c3.setAssignedToName("Karthik Raj");
        c3.setStatus(Complaint.STATUS_RESOLVED);
        c3.setResolutionNote("Cleaned dust filters and topped up refrigerant gas.");
        c3.setCreatedAt(now - TimeUnit.DAYS.toMillis(4));
        c3.setUpdatedAt(now - TimeUnit.DAYS.toMillis(2));
        c3.setResolvedAt(now - TimeUnit.DAYS.toMillis(2));
        list.add(c3);

        Complaint c4 = new Complaint("cmp_4", "user_demo_2", "cat_cleaning", "Cleaning",
                "Lobby floor slippery near lift",
                "Water puddle near the ground-floor lift entrance creating a slipping hazard.",
                "Block B, Ground Lobby", Complaint.PRIORITY_URGENT);
        c4.setUserName("Priya Sharma");
        c4.setCreatedAt(now - TimeUnit.MINUTES.toMillis(45));
        c4.setUpdatedAt(c4.getCreatedAt());
        list.add(c4);

        Complaint c5 = new Complaint("cmp_5", DEMO_RESIDENT_ID, "cat_painting", "Painting & Seepage",
                "Wall dampness near bedroom window",
                "Paint is peeling on the outer corner wall after recent rain.",
                "Block A, Flat 204", Complaint.PRIORITY_MEDIUM);
        c5.setUserName("Arjun Kumar");
        c5.setCreatedAt(now - TimeUnit.DAYS.toMillis(3));
        c5.setUpdatedAt(c5.getCreatedAt());
        list.add(c5);

        Complaint c6 = new Complaint("cmp_6", "user_demo_2", "cat_handyman", "Carpentry & Locks",
                "Main door latch jamming",
                "Key turns stiffly and the deadbolt occasionally sticks when locking.",
                "Block B, Flat 502", Complaint.PRIORITY_MEDIUM);
        c6.setUserName("Priya Sharma");
        c6.setAssignedToId(DEMO_TECH_ID);
        c6.setAssignedToName("Karthik Raj");
        c6.setStatus(Complaint.STATUS_RESOLVED);
        c6.setResolutionNote("Aligned strike plate and lubricated lock cylinder.");
        c6.setCreatedAt(now - TimeUnit.DAYS.toMillis(6));
        c6.setUpdatedAt(now - TimeUnit.DAYS.toMillis(5));
        c6.setResolvedAt(now - TimeUnit.DAYS.toMillis(5));
        list.add(c6);

        Complaint c7 = new Complaint("cmp_7", DEMO_RESIDENT_ID, "cat_security", "Security & Gates",
                "Basement gate sensor unresponsive",
                "Automated barrier at Basement B1 exit fails to detect resident tags.",
                "Parking Basement B1", Complaint.PRIORITY_HIGH);
        c7.setUserName("Arjun Kumar");
        c7.setAssignedToId(DEMO_TECH_ID);
        c7.setAssignedToName("Karthik Raj");
        c7.setStatus(Complaint.STATUS_IN_PROGRESS);
        c7.setResolutionNote("Checking RFID reader wiring with vendor.");
        c7.setCreatedAt(now - TimeUnit.HOURS.toMillis(14));
        c7.setUpdatedAt(now - TimeUnit.HOURS.toMillis(6));
        list.add(c7);

        Complaint c8 = new Complaint("cmp_8", "user_demo_2", "cat_common", "Common Area",
                "Loose screw on garden bench",
                "Wooden slat on the east courtyard bench moves when seated.",
                "Central Courtyard Garden", Complaint.PRIORITY_LOW);
        c8.setUserName("Priya Sharma");
        c8.setCreatedAt(now - TimeUnit.DAYS.toMillis(2));
        c8.setUpdatedAt(c8.getCreatedAt());
        list.add(c8);

        return list;
    }

    @NonNull
    public static List<LearningMaterial> buildSampleMaterials(long now) {
        List<LearningMaterial> list = new ArrayList<>();

        LearningMaterial m1 = new LearningMaterial(
                "mat_breaker",
                "Resetting a Tripped Circuit Breaker",
                "Safe step-by-step instructions to restore apartment power before raising a ticket.",
                "1. Switch off heavy appliances like heaters, ovens, and ACs.\n"
                        + "2. Open the distribution panel and spot the tripped breaker.\n"
                        + "3. Firmly push the switch fully to OFF, then back to ON.\n"
                        + "4. Never touch exposed wiring or reset a wet panel.\n"
                        + "5. If it trips again immediately, leave it OFF and file an Electrical complaint in Fixora.",
                "cat_electrical", "Electrical", LearningMaterial.TYPE_GUIDE, 3);
        m1.setFeatured(true);
        m1.setViewCount(128);
        m1.setCreatedAt(now - TimeUnit.DAYS.toMillis(14));
        list.add(m1);

        LearningMaterial m2 = new LearningMaterial(
                "mat_leak",
                "Quick Guide to Handling Water Leaks",
                "Minimize water damage in minutes while waiting for the apartment plumber.",
                "1. Turn the nearest angle/shut-off valve clockwise to stop flow.\n"
                        + "2. Place a bucket and dry towels directly beneath the drip.\n"
                        + "3. Disconnect floor-level extension cords if water spreads.\n"
                        + "4. Capture a clear photo and report under Plumbing with High priority.",
                "cat_plumbing", "Plumbing", LearningMaterial.TYPE_CHECKLIST, 4);
        m2.setFeatured(true);
        m2.setViewCount(96);
        m2.setCreatedAt(now - TimeUnit.DAYS.toMillis(12));
        list.add(m2);

        LearningMaterial m3 = new LearningMaterial(
                "mat_ac_filter",
                "Monthly AC Filter Care Checklist",
                "Keep airflow clean, cool rooms faster, and lower monthly electricity bills.",
                "1. Turn off power at the AC isolator switch.\n"
                        + "2. Lift the front panel and slide out both mesh filters.\n"
                        + "3. Rinse gently under lukewarm water—avoid harsh brushes.\n"
                        + "4. Air-dry completely in shade before reinstalling.\n"
                        + "5. Run fan mode for 10 minutes to verify smooth airflow.",
                "cat_ac", "AC & HVAC", LearningMaterial.TYPE_CHECKLIST, 3);
        m3.setFeatured(true);
        m3.setViewCount(84);
        m3.setCreatedAt(now - TimeUnit.DAYS.toMillis(10));
        list.add(m3);

        LearningMaterial m4 = new LearningMaterial(
                "mat_drain",
                "Preventing Kitchen & Bathroom Drain Clogs",
                "Everyday apartment habits that keep pipes flowing smoothly year-round.",
                "1. Never pour cooking oil, ghee, or coffee grounds down the sink.\n"
                        + "2. Fit fine mesh strainers over kitchen and shower drains.\n"
                        + "3. Flush sinks weekly with hot water to loosen residue.\n"
                        + "4. Report slow drainage early before a complete blockage occurs.",
                "cat_plumbing", "Plumbing", LearningMaterial.TYPE_ARTICLE, 2);
        m4.setViewCount(63);
        m4.setCreatedAt(now - TimeUnit.DAYS.toMillis(9));
        list.add(m4);

        LearningMaterial m5 = new LearningMaterial(
                "mat_electrical_safety",
                "Apartment Electrical Safety Essentials",
                "Recognize warning signs like warm sockets, buzzing switches, or dimming lights.",
                "1. Avoid daisy-chaining high-wattage appliances on one extension strip.\n"
                        + "2. Replace cracked faceplates or loose plug sockets promptly.\n"
                        + "3. Test your RCCB/ELCB safety button once every 3 months.\n"
                        + "4. Keep appliance cords clear of wet kitchen countertops.",
                "cat_electrical", "Electrical", LearningMaterial.TYPE_GUIDE, 5);
        m5.setViewCount(71);
        m5.setCreatedAt(now - TimeUnit.DAYS.toMillis(7));
        list.add(m5);

        LearningMaterial m6 = new LearningMaterial(
                "mat_seepage",
                "How to Spot & Stop Early Wall Seepage",
                "Catch peeling paint, musty odor, and hairline cracks before monsoon season.",
                "1. Inspect outer window frames and AC drain lines for damp streaks.\n"
                        + "2. Check bathroom tile grout lines for missing filler.\n"
                        + "3. Ventilate damp rooms daily to reduce fungal patches.\n"
                        + "4. Report exterior cracks early under Painting & Seepage.",
                "cat_painting", "Painting & Seepage", LearningMaterial.TYPE_ARTICLE, 3);
        m6.setViewCount(45);
        m6.setCreatedAt(now - TimeUnit.DAYS.toMillis(5));
        list.add(m6);

        LearningMaterial m7 = new LearningMaterial(
                "mat_fire_faq",
                "Fire & Emergency Exit Readiness FAQ",
                "Answers to common apartment safety questions and evacuation tips.",
                "Q: Should I use the lift during a fire alarm?\n"
                        + "A: Never—always use the stairwell exits.\n\n"
                        + "Q: Where are fire extinguishers located?\n"
                        + "A: Next to the lift lobby on every floor and inside Basement B1.\n\n"
                        + "Q: What if an exit corridor is blocked?\n"
                        + "A: Raise an Urgent ticket under Security & Gates immediately.",
                "cat_security", "Security & Gates", LearningMaterial.TYPE_FAQ, 3);
        m7.setViewCount(52);
        m7.setCreatedAt(now - TimeUnit.DAYS.toMillis(4));
        list.add(m7);

        LearningMaterial m8 = new LearningMaterial(
                "mat_seasonal",
                "Seasonal Apartment Maintenance Checklist",
                "A simple quarterly walkthrough to keep your home trouble-free.",
                "1. Clean AC filters and balcony drainage outlets.\n"
                        + "2. Check door hinges, window locks, and balcony latches.\n"
                        + "3. Inspect under-sink pipes for slow moisture buildup.\n"
                        + "4. Verify intercom handset audio and doorbell chime.",
                "cat_handyman", "Carpentry & Locks", LearningMaterial.TYPE_CHECKLIST, 4);
        m8.setViewCount(39);
        m8.setCreatedAt(now - TimeUnit.DAYS.toMillis(2));
        list.add(m8);

        LearningMaterial m9 = new LearningMaterial(
                "mat_filing_guide",
                "How to Write an Effective Apartment Complaint",
                "Clear titles, exact locations, and photos help maintenance teams fix issues twice as fast.",
                "1. State the exact problem in the title (avoid vague labels like \"Help\").\n"
                        + "2. Include block, flat number, and room or floor.\n"
                        + "3. Mention when the issue started and how often it happens.\n"
                        + "4. Attach one bright, clear photo when safe.\n\n"
                        + "Example:\n"
                        + "Weak: \"Water problem in kitchen.\"\n"
                        + "Strong: \"Block A Flat 204 — Steady drip from cold-water angle valve under kitchen sink since 8 AM. Shut-off valve temporarily closed.\"",
                "cat_common", "Complaints", LearningMaterial.TYPE_GUIDE, 4);
        m9.setFeatured(true);
        m9.setViewCount(112);
        m9.setCreatedAt(now - TimeUnit.DAYS.toMillis(1));
        list.add(m9);

        LearningMaterial m10 = new LearningMaterial(
                "mat_resident_rights",
                "Understanding Your Resident Rights",
                "Know your rights regarding timely repairs, safe common areas, and fair escalation.",
                "1. Right to Timely Maintenance: Essential services like water, power, lifts, and fire safety must be addressed promptly.\n"
                        + "2. Right to Written Updates: Every submitted complaint should show a clear status (Pending, In Progress, Resolved, or Rejected with reason).\n"
                        + "3. Right to Safe Common Spaces: Stairwells, corridors, lobbies, and parking must stay well-lit and hazard-free.\n"
                        + "4. Right to Escalate: Unresolved urgent issues may be escalated to the Resident Welfare Association committee.\n\n"
                        + "Example:\n"
                        + "If a lobby water leak remains Pending for more than 48 hours after logging in Fixora, cite the complaint date, attached photo, and status history when requesting committee escalation.",
                "cat_security", "Resident Rights", LearningMaterial.TYPE_ARTICLE, 5);
        m10.setFeatured(true);
        m10.setViewCount(140);
        m10.setCreatedAt(now - TimeUnit.HOURS.toMillis(12));
        list.add(m10);

        LearningMaterial m11 = new LearningMaterial(
                "mat_billing_rights",
                "Transparent Maintenance & Repair Responsibilities",
                "Understand what is typically covered by the society versus individual flat owners.",
                "1. Society Common Responsibilities: Lifts, exterior wall seepage, main corridor lighting, overhead tanks, and main gate automation.\n"
                        + "2. Resident Inside-Flat Items: Interior taps, light fixtures, private AC units, and cabinet hardware.\n"
                        + "3. Always request an itemized written note before approving paid replacements.\n\n"
                        + "Example:\n"
                        + "A leaking vertical riser pipe inside the building shaft is a shared society repair, whereas a worn kitchen mixer washer inside Flat 204 is typically maintained by the resident.",
                "cat_common", "Resident Rights", LearningMaterial.TYPE_FAQ, 4);
        m11.setViewCount(67);
        m11.setCreatedAt(now - TimeUnit.HOURS.toMillis(6));
        list.add(m11);

        return list;
    }

    private static List<SavedMaterial> buildSampleSavedMaterials(
            List<LearningMaterial> materials, long now) {
        List<SavedMaterial> saved = new ArrayList<>();
        if (materials.size() >= 3) {
            SavedMaterial s1 = new SavedMaterial("sav_1", DEMO_RESIDENT_ID, materials.get(0),
                    "Check main panel first before calling electrician.");
            s1.setSavedAt(now - TimeUnit.DAYS.toMillis(3));
            saved.add(s1);

            SavedMaterial s2 = new SavedMaterial("sav_2", DEMO_RESIDENT_ID, materials.get(1),
                    "Kitchen shut-off valve is behind the left door.");
            s2.setSavedAt(now - TimeUnit.DAYS.toMillis(1));
            saved.add(s2);

            SavedMaterial s3 = new SavedMaterial("sav_3", "user_demo_2", materials.get(2),
                    "Clean living room AC filter every 1st Sunday.");
            s3.setSavedAt(now - TimeUnit.HOURS.toMillis(18));
            saved.add(s3);
        }
        return saved;
    }

    private static void insertCategoryIgnore(SQLiteDatabase db, Category cat) {
        ContentValues cv = new ContentValues();
        cv.put(Categories.ID, cat.getId());
        cv.put(Categories.NAME, cat.getName());
        cv.put(Categories.DESCRIPTION, cat.getDescription());
        cv.put(Categories.ICON_NAME, cat.getIconName());
        cv.put(Categories.DISPLAY_ORDER, cat.getDisplayOrder());
        cv.put(Categories.ACTIVE, cat.isActive() ? 1 : 0);
        cv.put(Categories.COMPLAINT_COUNT, cat.getComplaintCount());
        cv.put(Categories.CREATED_AT, cat.getCreatedAt());
        db.insertWithOnConflict(Categories.TABLE, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
    }

    private static void insertUserIgnore(SQLiteDatabase db, User u, String plainPassword) {
        ContentValues cv = new ContentValues();
        cv.put(Users.ID, u.getId());
        cv.put(Users.FULL_NAME, u.getFullName());
        cv.put(Users.EMAIL, u.getEmail().trim().toLowerCase(Locale.ROOT));
        cv.put(Users.PHONE, u.getPhone());
        cv.put(Users.ADDRESS, u.getAddress());
        cv.put(Users.ROLE, u.getRole());
        cv.put(Users.PROFILE_IMAGE_URL, u.getProfileImageUrl());
        cv.put(Users.PASSWORD_HASH, PasswordHasher.hash(plainPassword));
        cv.put(Users.ACTIVE, u.isActive() ? 1 : 0);
        cv.put(Users.CREATED_AT, u.getCreatedAt());
        cv.put(Users.UPDATED_AT, u.getUpdatedAt());
        db.insertWithOnConflict(Users.TABLE, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
    }

    private static void insertComplaintIgnore(SQLiteDatabase db, Complaint cmp) {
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
        db.insertWithOnConflict(Complaints.TABLE, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
    }

    private static void insertMaterialIgnore(SQLiteDatabase db, LearningMaterial m) {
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
        db.insertWithOnConflict(LearningMaterials.TABLE, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
    }

    private static void insertSavedIgnore(SQLiteDatabase db, SavedMaterial s) {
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
        db.insertWithOnConflict(SavedMaterials.TABLE, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
    }

    private static void recomputeCategoryCounts(SQLiteDatabase db) {
        db.execSQL("UPDATE " + Categories.TABLE + " SET " + Categories.COMPLAINT_COUNT + " = "
                + "(SELECT COUNT(*) FROM " + Complaints.TABLE + " WHERE "
                + Complaints.TABLE + "." + Complaints.CATEGORY_ID + " = "
                + Categories.TABLE + "." + Categories.ID + ")");
    }

    private static final class UserSeed {
        final User user;
        final String plainPassword;

        UserSeed(User user, String plainPassword) {
            this.user = user;
            this.plainPassword = plainPassword;
        }
    }
}
