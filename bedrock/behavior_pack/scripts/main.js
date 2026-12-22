import { world, system, ItemStack } from "@minecraft/server";
import { ActionFormData } from "@minecraft/server-ui";

const TIERS = {
  "wehbi:copper_backpack": { name: "Kupfer", slots: 9 },
  "wehbi:iron_backpack": { name: "Eisen", slots: 18 },
  "wehbi:gold_backpack": { name: "Gold", slots: 27 },
  "wehbi:diamond_backpack": { name: "Diamant", slots: 36 },
  "wehbi:netherite_backpack": { name: "Netherit", slots: 54 }
};
const PROPERTY = "wehbi:backpack_data";

world.afterEvents.worldInitialize.subscribe(({ propertyRegistry }) => {
  const definition = new DynamicPropertiesDefinition();
  definition.defineString(PROPERTY, 32767);
  propertyRegistry.registerEntityTypeDynamicProperties(definition, EntityTypes.get("minecraft:player"));
});

function readStorage(player) {
  try {
    const raw = player.getDynamicProperty(PROPERTY);
    return raw ? JSON.parse(raw) : {};
  } catch { return {}; }
}
function writeStorage(player, data) {
  player.setDynamicProperty(PROPERTY, JSON.stringify(data).slice(0, 32767));
}
function stackData(stack) {
  return stack ? { id: stack.typeId, count: stack.amount } : null;
}
function makeStack(data) {
  return data ? new ItemStack(data.id, data.count) : undefined;
}

async function openBackpack(player, backpackId) {
  const tier = TIERS[backpackId];
  if (!tier) return;
  const inventory = player.getComponent("minecraft:inventory")?.container;
  if (!inventory) return;
  const all = readStorage(player);
  const slots = Array.isArray(all[backpackId]) ? all[backpackId] : Array(tier.slots).fill(null);

  const form = new ActionFormData()
    .title(`WEHBI RUCKSACK - ${tier.name}`)
    .body(`Speicherplätze: ${tier.slots}\nWähle einen Platz. Leere Plätze lagern den ersten normalen Gegenstand aus deinem Inventar ein; belegte Plätze geben ihn zurück.`);
  for (let i = 0; i < tier.slots; i++) {
    const entry = slots[i];
    form.button(entry ? `§aPlatz ${i + 1}: ${entry.id} x${entry.count}§r\nZurücknehmen` : `§7Platz ${i + 1}: leer§r\nGegenstand einlagern`);
  }
  const response = await form.show(player);
  if (response.canceled || response.selection === undefined) return;
  const index = response.selection;
  let selectedSlot = -1;\n  let selected;\n  for (let slot = 0; slot < inventory.size; slot++) {\n    const candidate = inventory.getItem(slot);\n    if (candidate && !TIERS[candidate.typeId]) { selectedSlot = slot; selected = candidate; break; }\n  }
  if (slots[index]) {
    const stored = makeStack(slots[index]);
    const leftover = inventory.addItem(stored);
    if (leftover) {
      player.sendMessage("§cDein Inventar ist voll. Der Rucksackplatz bleibt belegt.");
      return;
    }
    slots[index] = null;
  } else {
    if (!selected || TIERS[selected.typeId]) {
      player.sendMessage("§cHalte zuerst einen normalen Gegenstand in deiner aktiven Hand.");
      return;
    }
    slots[index] = stackData(selected);
    inventory.setItem(selectedSlot, undefined);
  }
  all[backpackId] = slots;
  writeStorage(player, all);
  player.sendMessage(`§aWEHBI ${tier.name}: Rucksackplatz ${index + 1} aktualisiert.`);
}

world.afterEvents.itemUse.subscribe(({ source, itemStack }) => {
  if (!source || source.typeId !== "minecraft:player" || !TIERS[itemStack.typeId]) return;
  system.run(() => openBackpack(source, itemStack.typeId));
});
