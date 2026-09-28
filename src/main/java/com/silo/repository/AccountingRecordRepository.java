package com.silo.repository;

import com.silo.entity.AccountingRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AccountingRecordRepository
        extends JpaRepository<AccountingRecord, Long> {

}