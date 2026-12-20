package com.qa.framework.base;

import com.qa.framework.db.DbClient;
import org.testng.SkipException;
import org.testng.annotations.BeforeClass;

/**
 * Parent of database-only test classes.
 * Skips the class with a clear message if PostgreSQL is not running,
 * instead of failing every test with a connection error.
 */
public abstract class BaseDbTest {

    protected DbClient db;

    @BeforeClass(alwaysRun = true)
    public void connectToDb() {
        db = requireDb();
    }

    /** Also used by DB tests that extend the UI or API base class. */
    public static DbClient requireDb() {
        DbClient client = new DbClient();
        if (!client.isReachable()) {
            throw new SkipException("PostgreSQL is not reachable. Start it and load sql/01_schema.sql + sql/02_seed.sql");
        }
        return client;
    }
}
