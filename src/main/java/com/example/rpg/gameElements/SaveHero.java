package com.example.rpg.gameElements;

import com.example.rpg.enums.ClassType;
import com.example.rpg.enums.EquipmentType;
import com.example.rpg.enums.Zone;
import com.example.rpg.equipment.ChestArmor;
import com.example.rpg.equipment.Weapon;
import com.example.rpg.gameCharacter.HeroTemplate;
import jakarta.persistence.*;

import java.util.HashMap;
import java.util.Map;

@Entity
@Table(
        name = "save_heroes",
        uniqueConstraints = @UniqueConstraint(columnNames = {"save_id", "template_id"})
)
public class SaveHero {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "save_id", nullable = false)
    private GameSave gameSave;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "template_id", nullable = false)
    private HeroTemplate template;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClassType classType;

    @Column(nullable = false)
    private String name;

    private int level = 1;
    private int experience = 0;
    private int nextLevelExperience = 100;

    private int hp;
    private int maxHp;
    private int mana;
    private int maxMana;
    private int attack;
    private int defense;
    private int magic;
    private int resistance;
    private int dexterity;
    private int force;
    private int constitution;
    private int charisma;
    private int intelligence;
    private int wisdom;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Zone currentZone = Zone.CAMP_SITE;

    @ManyToOne(fetch = FetchType.LAZY)
    private Weapon weapon;

    @ManyToOne(fetch = FetchType.LAZY)
    private ChestArmor chestArmor;

    @ElementCollection
    @CollectionTable(
            name = "save_hero_inventory",
            joinColumns = @JoinColumn(name = "save_hero_id")
    )
    @MapKeyColumn(name = "equipment_id")
    @Column(name = "equipment_type")
    @Enumerated(EnumType.STRING)
    private Map<Long, EquipmentType> inventory = new HashMap<>();

    public static SaveHero fromTemplateLevel1(GameSave save, HeroTemplate template) {
        SaveHero hero = new SaveHero();
        hero.gameSave = save;
        hero.template = template;
        hero.classType = template.getClassType();
        hero.name = template.getName();
        hero.level = 1;
        hero.experience = 0;
        hero.nextLevelExperience = 100;
        hero.maxHp = template.getMaxHp();
        hero.hp = template.getHp();
        hero.maxMana = template.getMaxMana();
        hero.mana = template.getMana();
        hero.attack = template.getAttack();
        hero.defense = template.getDefense();
        hero.magic = template.getMagic();
        hero.resistance = template.getResistance();
        hero.dexterity = template.getDexterity();
        hero.force = template.getForce();
        hero.charisma = template.getCharisma();
        hero.constitution = template.getConstitution();
        hero.intelligence = template.getIntelligence();
        hero.wisdom = template.getWisdom();
        hero.currentZone = template.getCurrentZone();
        return hero;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public GameSave getGameSave() {
        return gameSave;
    }

    public void setGameSave(GameSave gameSave) {
        this.gameSave = gameSave;
    }

    public HeroTemplate getTemplate() {
        return template;
    }

    public void setTemplate(HeroTemplate template) {
        this.template = template;
    }

    public ClassType getClassType() {
        return classType;
    }

    public void setClassType(ClassType classType) {
        this.classType = classType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getExperience() {
        return experience;
    }

    public void setExperience(int experience) {
        this.experience = experience;
    }

    public int getNextLevelExperience() {
        return nextLevelExperience;
    }

    public void setNextLevelExperience(int nextLevelExperience) {
        this.nextLevelExperience = nextLevelExperience;
    }

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        this.hp = hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public void setMaxHp(int maxHp) {
        this.maxHp = maxHp;
    }

    public int getMana() {
        return mana;
    }

    public void setMana(int mana) {
        this.mana = mana;
    }

    public int getMaxMana() {
        return maxMana;
    }

    public void setMaxMana(int maxMana) {
        this.maxMana = maxMana;
    }

    public int getAttack() {
        return attack;
    }

    public void setAttack(int attack) {
        this.attack = attack;
    }

    public int getDefense() {
        return defense;
    }

    public void setDefense(int defense) {
        this.defense = defense;
    }

    public int getMagic() {
        return magic;
    }

    public void setMagic(int magic) {
        this.magic = magic;
    }

    public int getResistance() {
        return resistance;
    }

    public void setResistance(int resistance) {
        this.resistance = resistance;
    }

    public int getDexterity() {
        return dexterity;
    }

    public void setDexterity(int dexterity) {
        this.dexterity = dexterity;
    }

    public Zone getCurrentZone() {
        return currentZone;
    }

    public void setCurrentZone(Zone currentZone) {
        this.currentZone = currentZone;
    }

    public Weapon getWeapon() {
        return weapon;
    }

    public void setWeapon(Weapon weapon) {
        this.weapon = weapon;
    }

    public ChestArmor getChestArmor() {
        return chestArmor;
    }

    public void setChestArmor(ChestArmor chestArmor) {
        this.chestArmor = chestArmor;
    }

    public Map<Long, EquipmentType> getInventory() {
        return inventory;
    }

    public void setInventory(Map<Long, EquipmentType> inventory) {
        this.inventory = inventory;
    }

    public int getIntelligence() {
        return intelligence;
    }

    public void setIntelligence(int intelligence) {
        this.intelligence = intelligence;
    }

    public int getCharisma() {
        return charisma;
    }

    public void setCharisma(int charisma) {
        this.charisma = charisma;
    }

    public int getConstitution() {
        return constitution;
    }

    public void setConstitution(int constitution) {
        this.constitution = constitution;
    }

    public int getForce() {
        return force;
    }

    public void setForce(int force) {
        this.force = force;
    }

    public int getWisdom() {
        return wisdom;
    }

    public void setWisdom(int wisdom) {
        this.wisdom = wisdom;
    }
}