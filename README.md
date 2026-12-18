# BitCask Key Value Storage Database (AP CSP Project)
<img width="439" height="134" alt="image" src="https://github.com/user-attachments/assets/1c6bdc03-ea76-4bce-a9d0-7c3fc2523f90" />
On my personal machine I got up to 3633 Records/s which is quite decent

A lightweight, log-structured key-value storage engine written in Java, inspired by the [Bitcask storage model](https://riak.com/assets/bitcask-intro.pdf).

## Overview

BitCask is an append-only key-value storage engine that stores records sequentially on disk while maintaining an in-memory index for efficient key lookups.

Instead of modifying existing records, updates are appended to the end of the data file. The in-memory index keeps track of the latest record associated with each key.

This project is an educational implementation exploring the fundamentals of storage engines, disk I/O, indexing, and persistent data structures.

## How It Works

BitCask uses two primary components:

### 1. Data File

All records are written sequentially to a data file.

Each record contains:

- **Key** – Identifies the record.
- **Value** – Stores the associated data.
- **Timestamp** – Records when the entry was created.
- **Active State** – Indicates whether the record is active.
- **Offset** – Tracks the record's position in the data file(calculated from file size)

Updates do not overwrite existing records. Instead, new records are appended, preserving the previous data.

### 2. In-Memory Index

An in-memory index maps keys to their corresponding record metadata.

This allows the storage engine to locate the latest record without scanning the entire data file for every lookup.

When the database starts, it reconstructs the index by scanning the existing data file and loading its records.

## Architecture

```text
             Application
                  |
                  v
           Key-Value Store
                  |
          +-------+-------+
          |               |
          v               v
      Data File       Key Directory
      (Disk)          (Memory)
          |               |
          v               v
     Append-only      Key -> Offset
       Records        Index
```

## Storage Model

The implementation follows an append-only storage approach:

1. A new record is serialized.
2. The record is appended to the data file.
3. The in-memory index is updated with the record's offset.
4. During startup, the data file is scanned to reconstruct the index.

Older records remain in the data file, while the index references the latest version of each key.

### Deletion

Records support an active-state flag, allowing entries to be marked as inactive rather than physically removing them from the data file.

This follows the general concept of tombstones(isActive bool in my case) used in log-structured storage systems.

## Technologies

- **Language:** Java
- **JDK:** Java 8
- **I/O:** Java DataInputStream and DataOutputStream
- **Storage:** Local binary file persistence
- **Indexing:** In-memory HashMap

## Project Goals

The primary goal of this project is to understand how storage engines work internally.

Areas explored include:

- Append-only disk storage
- Binary serialization and deserialization
- In-memory indexing
- Byte offsets and file positioning
- Database recovery and index reconstruction
- Record versioning and tombstones
- Persistent key-value storage

## Current Status

This is an experimental implementation inspired by the original BitCask model, and it is still under development and it is pretty unstable to say the least.

The project is intended for learning and experimentation rather than production database workloads.

## References

- [Bitcask: A Log-Structured Hash Table for Fast Key/Value Data](https://riak.com/assets/bitcask-intro.pdf)
- [Java I/O Documentation](https://docs.oracle.com/javase/8/docs/api/java/io/package-summary.html)
