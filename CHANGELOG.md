# Changelog

## [4.0.8] - 2026-12-19

### Feature
- Added API to support custom rocket launch pad
- Terraformer can now insert water only under the block

### Quality of Life
- Reduced textures size
    - Jar file is now 20% less size
- Rockets are now facing towards to the player when placed
- Dispenser can now dispense Buggy into the pad
- Fuel Loader now display fuel tank amount
- Only fill fluid tank in the most machines when actually needed
- Sneak and right-clicked at the Rockets and Buggy will now open the inventory
- Set valid tools for machine blocks to be mined faster
- Water Electrolyzer GUI is now display water tank amount
- Optimized Compact Workbench model
- Buggy Parts are now stackable to 64
- Optimized Space Station generation, closes #198
- Minor adjustment to JEI recipe
- Update Cheese Block to use item texture

### Bug Fixes
- Removed item split-drag restriction in Compressor GUI
- Fixed Cargo Loader not working on Buggy
- Fixed texture not rendered on Buggy back wheel covers and radar dish properly
- Replace raw GL calls, closes #235
- Fixed multiblock machine can place outside the world
    - Removed "Not enough room" message
- Fixed Evolved Enderman teleport glitch on client side
- Fixed Create Space Station achievement not triggering properly
- Fixed oxygen tank overlay renderer when on window mode
- Fixed fall sound on using Hydraulic Platform when descending
- Fixed radar dish animation on player frequency module to be smoother
- Fixed radar dish animation on Buggy to be smoother
- Fixed multiblock machine dropped when break with creative mode
- Fixed item display for Compact Workbench
- Fixed shift-clicked in the machine output slot does not give experiences
    - Affected on Electric Furnace, Compressors and Circuit Fabricator
- Fixed possible classloading deadlock for biome reference
- Fixed canisters, battery and oxygen tanks can be used to repair in anvil, closes #88
- Fixed sapphire ore not being affected by fortune (#248)
- Fixed Cheese Block returning a vanilla cake when using the pick block (#248)
- Fixed Alien Villagers generating a new trades list when the player trades once or more (#248)
- fix: register aluminum dust and its model when AE2 is loaded without IC2 (#250)
- AE2 integrated optimization (#195)
- Removed deprecated recipes for canned food items (#248)

### Misc
- Update French translation (#251)
- Removed unused slot from Gas Liquefier
- Updated Sealable Pipe and block textures (#248)
- Updated parachute textures to match the 1.12 wool changes (#248)
- Updated Circuit Fabricator GUI to lower the diamond by one pixel and use the newer silicone texture (#248)
