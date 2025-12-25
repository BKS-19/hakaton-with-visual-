package com.tns.calculator.services;

import com.tns.calculator.models.BaseStationType;

public class EquipmentDatabase {

    public BaseStationType[] getAllEquipment() {
        return BaseStationType.values();
    }

    public String getEquipmentDetails() {
        StringBuilder sb = new StringBuilder();
        sb.append("     ДОСТУПНОЕ ОБОРУДОВАНИЕ    \n\n");

        for (BaseStationType equipment : BaseStationType.values()) {
            sb.append(String.format("• %s\n", equipment.getName()));
            sb.append(String.format("  Стандарт: %s\n", equipment.getStandard()));
            sb.append(String.format("  Площадь покрытия: %.2f км²\n", equipment.getCoverageArea()));
            sb.append(String.format("  Частота: %d Гц\n", equipment.getFrequency()));
            sb.append(String.format("  Антенна: %s\n", equipment.getAntennaType()));
            sb.append(String.format("  Хэндовер: %s\n\n", equipment.getHandoverRange()));
        }

        return sb.toString();
    }
}