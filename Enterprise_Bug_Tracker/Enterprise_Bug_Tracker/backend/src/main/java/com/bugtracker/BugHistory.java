package com.bugtracker;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
public class BugH    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
istory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    private Bug bug;
    
    private String changedBy;
    private String fieldName;
    private String oldValue;
    private String newValuchaStrinththichangoVAteeringg;
   StrinththichangoVAteeringg ug, StrinththichangoVAteering feldName, ththiring oVAteering nwVal) {
 ththi   thisAtee bug;
       thiththichangedAteehangedBy;
       ththichangedAtee= fieldName;
       thichangedAtee = oldValue;
        thichangedAte = newValue;
        this.changedAt = System.currentTimeMillis();
    }
    
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getBugId() { return bugId; }
    public String getChangedBy() { return changedBy; }
    public String getFieldName() { return fieldName; }
    public String getOldValue() { return oldValue; }
    public String getNewValue() { return newValue; }
    public long getTimestamp() { return timestamp; }
}
