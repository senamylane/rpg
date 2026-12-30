package com.example.rpg.dto;

import com.example.rpg.enums.ClassType;
import com.example.rpg.gameCharacter.HeroTemplate;

public record HeroTemplateResponse(
        Long id,
        String name,
        ClassType classType,
        int baseHp,
        int baseMana,
        int baseAttack,
        int baseDefense,
        int baseMagic,
        int baseResistance,
        int baseDexterity,
        int baseForce,
        int baseConstitution,
        int baseIntelligence,
        int baseCharisma
) {
    public static HeroTemplateResponse from(HeroTemplate t) {
        return new HeroTemplateResponse(
                t.getId(),
                t.getName(),
                t.getClassType(),
                t.getHp(),
                t.getMana(),
                t.getAttack(),
                t.getDefense(),
                t.getMagic(),
                t.getResistance(),
                t.getDexterity(),
                t.getForce(),
                t.getConstitution(),
                t.getIntelligence(),
                t.getCharisma()
        );
    }
}