---
icon: database
---

# Database

HavenBags has 4 ways of storing data, for the way you prefer to use.

You can find the config entry controlling the type here: [#save-type](config.yml.md#save-type "mention")

## Database Types

### 1. Files

Store each bag in their own file on the server under `../plugins/HavenBags/bags` in yaml format.

#### Pros & Cons

Pros: This makes each bag significantly easier to edit, as the data is stored in plain text accessible by most basic text editors.

Cons: Saving and loading bags is significantly slower, as the server has to write/read each bag file.<br>

### 2. SQLite (Default)

Store all bag in a single localized database file under `../plugins/HavenBags/database.db`

#### Pros & Cons

Pros: Significantly faster saving and loading, as well as much faster to back up.

Cons: Harder to edit as it requires an editor application like [DB Browser (SQLite)](https://sqlitebrowser.org).<br>

### 3. MySQL

Store all bags on an external database off-server.

#### Pros & Cons

Pros: Saves space locally and the data is accessible without access to the server itself.

Cons: Very slow loading and saving compared to the other types, and harder to edit as it requires an editor application like [MySQL Workbench by ORACLE](https://dev.mysql.com/downloads/workbench/).\
_(Or if your hosting has a built-in database browser)_<br>

### 4. MySQLPlus

Stores bags the same way as MySQL, but saves and loads bags on-demand rather than caching them in memory.

#### Pros & Cons

Pros: On-demand saving and loading, allowing bags to be used across servers sharing the database.

Cons: Constantly writes and read data onto the database, whenever a bag is marked as changed.<br>
