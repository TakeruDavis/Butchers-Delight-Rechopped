# Changelog

## 0.2.0-BETA.1

### New carcasses
- Cow, pig, goat, llama and rabbit added
  - Goat and llama carcasses can be dyed and sheared (their wool can also be burned off on a roaster)
- Heads for cow, pig, goat and llama
- Skulls for cow, goat and sheep
  - Cow skull ported from the original mod, with model touch-ups
  - Goat and sheep rough prototypes
  - Acquired via smelting the respective heads in a furnace
  - Can be broken down into bone meal

### Hides and tanning rack
- New block: tanning rack
- Skinning drops hides, or furs from unsheared sheep, goats and llamas
- Furs can be sheared on the rack to wool, turns the fur into a matching hide
- Hide can be scraped on the rack into either leather, or at least leather scraps
- Skinning and scraping work with anything tagged as `butchers_delight_rechopped:skinning_tools`
  - Tag already includes non-wooden swords plus `forge:tools/knives`
- Leather scraps can be combined into leather, similar to vanilla rabbit hide
- Furs can be dyed, llamas and goats too

### Butchering
- Order on the hook: head, skin, then legs, with a hint if you skip a step
- Cooked carcasses can't be skinned, but can be cut up with the skin on
- Cows and goats can be dehorned, horns carry over to heads and skulls
- Carcasses not supported by a hook or block below them fall down

### Details
- Carcasses, heads and hides keep their variant, color and horns
- Level of detail shown in tooltips can be configured (tooltipDetail in client config)
- Added sounds (using vanilla sounds, but with custom pitch and subtitles)

### Compatibility
- Create
  - Hooks, hooked carcasses and roasters move on contraptions
- Jade
  - Tooltips from inventory are also shown in Jade
- Dyenamics + Dye Depot
  - Their dyes can be applied to carcasses of sheep, llamas and goats
  - Additionally Dyenamics' light emitting dyes will continue emitting it from carcasses, furs and heads
- More Mob Variants
  - Chicken, pig, cow and sheep carcasses keep their variant and so do the heads
- Colourful Llamas + Colourful Goats
  - Their colored animals become carcasses of matching color

### Important
- GeckoLib 4.8.3 or newer is now required

## 0.1.0-ALPHA

- Sheep and chicken carcass prototypes
- Hook, roaster and cleaver
- Ability to take a sheep carcass apart when hooked: head, legs, body, spine
- Cooking carcasses on the roaster
  - Unsheared sheep's wool gets burned off first, with a chance to drop charcoal
- Sheep head prototype
- Tooltips for wool color, stage and removed legs