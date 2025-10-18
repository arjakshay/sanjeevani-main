// modules/health/service/DrugInteractionService.java
package com.whitelilly.sanjeevani.modules.health.service;

import com.whitelilly.sanjeevani.modules.health.model.dto.DrugInteractionCheck;
import com.whitelilly.sanjeevani.modules.health.model.entity.Medication;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
public class DrugInteractionService {

    // Known critical drug interactions (in a real app, this would be from a database)
    private final Set<String> criticalInteractions = new HashSet<>(Arrays.asList(
            "WARFARIN-ASPIRIN", "WARFARIN-IBUPROFEN", "WARFARIN-NAPROXEN",
            "SIMVASTATIN-GEMFIBROZIL", "SIMVASTATIN-AMIODARONE",
            "LISINOPRIL-SPIROLACTONE", "LISINOPRIL-TRIMETHOPRIM",
            "DIGOXIN-AMIODARONE", "DIGOXIN-VERAPAMIL",
            "LEVOTHYROXINE-CALCIUM", "LEVOTHYROXINE-IRON"
    ));

    // Known moderate interactions
    private final Set<String> moderateInteractions = new HashSet<>(Arrays.asList(
            "METFORMIN-ACEBUTOLOL", "METFORMIN-CIMETIDINE",
            "ATORVASTATIN-CLARITHROMYCIN", "ATORVASTATIN-ITRACONAZOLE",
            "OMEPRAZOLE-CLOPIDOGREL", "OMEPRAZOLE-METHOTREXATE"
    ));

    public DrugInteractionCheck checkInteractions(String newDrugName, String dosage, List<Medication> currentMedications) {
        DrugInteractionCheck check = new DrugInteractionCheck();

        if (currentMedications == null || currentMedications.isEmpty()) {
            return check;
        }

        String normalizedNewDrug = normalizeDrugName(newDrugName);

        for (Medication currentMed : currentMedications) {
            if (!currentMed.isActive()) continue;

            String normalizedCurrentDrug = normalizeDrugName(currentMed.getDrugName());

            // Check for critical interactions
            String interactionKey1 = normalizedNewDrug + "-" + normalizedCurrentDrug;
            String interactionKey2 = normalizedCurrentDrug + "-" + normalizedNewDrug;

            if (criticalInteractions.contains(interactionKey1) || criticalInteractions.contains(interactionKey2)) {
                check.addInteraction(
                        String.format("CRITICAL: %s interacts with %s - Risk of severe adverse effects",
                                newDrugName, currentMed.getDrugName()),
                        true
                );
            }
            else if (moderateInteractions.contains(interactionKey1) || moderateInteractions.contains(interactionKey2)) {
                check.addInteraction(
                        String.format("MODERATE: %s may interact with %s - Monitor closely",
                                newDrugName, currentMed.getDrugName()),
                        false
                );
            }

            // Check for therapeutic duplication
            if (normalizedNewDrug.equals(normalizedCurrentDrug)) {
                check.addInteraction(
                        String.format("DUPLICATION: %s is already prescribed to patient", newDrugName),
                        false
                );
            }

            // Check for drug class interactions (simplified)
            checkDrugClassInteractions(newDrugName, currentMed.getDrugName(), check);
        }

        log.info("Drug interaction check for {}: {} interactions found ({} critical)",
                newDrugName, check.getInteractions().size(), check.getCriticalInteractions().size());

        return check;
    }

    private void checkDrugClassInteractions(String drug1, String drug2, DrugInteractionCheck check) {
        // Simplified drug class interaction check
        // In real implementation, this would use a comprehensive drug database

        Set<String> anticoagulants = Set.of("WARFARIN", "RIVAROXABAN", "APIXABAN", "DABIGATRAN");
        Set<String> nsaids = Set.of("IBUPROFEN", "NAPROXEN", "ASPIRIN", "CELECOXIB");
        Set<String> statins = Set.of("ATORVASTATIN", "SIMVASTATIN", "ROSUVASTATIN", "PRAVASTATIN");
        Set<String> antibiotics = Set.of("CLARITHROMYCIN", "ERYTHROMYCIN", "AZITHROMYCIN");

        String norm1 = normalizeDrugName(drug1);
        String norm2 = normalizeDrugName(drug2);

        // Anticoagulant + NSAID interaction
        if ((anticoagulants.contains(norm1) && nsaids.contains(norm2)) ||
                (anticoagulants.contains(norm2) && nsaids.contains(norm1))) {
            check.addInteraction(
                    String.format("MODERATE: %s (anticoagulant) with %s (NSAID) may increase bleeding risk",
                            drug1, drug2),
                    false
            );
        }

        // Statin + Antibiotic interaction
        if ((statins.contains(norm1) && antibiotics.contains(norm2)) ||
                (statins.contains(norm2) && antibiotics.contains(norm1))) {
            check.addInteraction(
                    String.format("MODERATE: %s (statin) with %s (antibiotic) may increase muscle toxicity risk",
                            drug1, drug2),
                    false
            );
        }
    }

    private String normalizeDrugName(String drugName) {
        if (drugName == null) return "";
        return drugName.toUpperCase()
                .replace("HCL", "")
                .replace("HYDROCHLORIDE", "")
                .replace("ACETATE", "")
                .replace("SODIUM", "")
                .replace("TABLET", "")
                .replace("CAPSULE", "")
                .replace("INJECTION", "")
                .replace("SYRUP", "")
                .trim();
    }

    // Method to add custom interaction rules for specific pharma products
    public void addCustomInteraction(String drug1, String drug2, boolean isCritical) {
        String interactionKey = normalizeDrugName(drug1) + "-" + normalizeDrugName(drug2);
        if (isCritical) {
            criticalInteractions.add(interactionKey);
        } else {
            moderateInteractions.add(interactionKey);
        }
        log.info("Added custom interaction rule: {} - {} (Critical: {})", drug1, drug2, isCritical);
    }
}