package com.fixora.app.database;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class DatabaseSecurityUnitTest {

    @Test
    public void passwordHasher_saltsAndVerifiesCorrectly() {
        String hash1 = PasswordHasher.hash("Fixora123");
        String hash2 = PasswordHasher.hash("Fixora123");

        assertNotEquals(hash1, hash2);
        assertTrue(PasswordHasher.verify("Fixora123", hash1));
        assertTrue(PasswordHasher.verify("Fixora123", hash2));
        assertFalse(PasswordHasher.verify("WrongPass", hash1));
        assertFalse(PasswordHasher.verify("Fixora123", "malformed"));
    }

    @Test
    public void contract_containsExpectedTablesAndForeignKeys() {
        assertTrue(FixoraDatabaseContract.Users.CREATE_TABLE.contains("CREATE TABLE users"));
        assertTrue(FixoraDatabaseContract.Categories.CREATE_TABLE.contains("CREATE TABLE categories"));
        assertTrue(FixoraDatabaseContract.Complaints.CREATE_TABLE.contains("FOREIGN KEY"));
        assertTrue(FixoraDatabaseContract.LearningMaterials.CREATE_TABLE.contains("CREATE TABLE learning_materials"));
        assertTrue(FixoraDatabaseContract.SavedMaterials.CREATE_TABLE.contains("UNIQUE(user_id, material_id)"));
    }
}
