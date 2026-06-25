# TODO Progress - SyncStay DB integration

## Completed
- [x] Understood project persistence approach (JPA + SQL init)
- [x] Compared project schema (`schema-mysql.sql`) vs provided MySQL DDL
- [x] Identified required updates: schema SQL + JPA entities + repositories + remove local file persistence

## In progress / Next
- [x] Update `src/main/resources/db/schema-mysql.sql` to match provided MySQL DDL (IDs/enums/FKs)


- [ ] Update `src/main/resources/db/schema-h2.sql` to match logical schema (for testing)
- [ ] Add/adjust JPA entities to cover missing tables (room_allocations, payments, notifications)
- [ ] Remove legacy file repositories and any remaining local save references
- [ ] Delete local DB files in `data/` if they represent old H2 state
- [ ] Fix JAVA_HOME issue to run tests/start server

