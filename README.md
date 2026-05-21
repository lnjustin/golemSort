# Smart Copper Golems

Server-side Copper Golem item transport for vanilla-style storage sorting.

Copper Golems pick up items from Copper Chests, look for item frames attached to nearby storage chests, and deliver items to matching framed chests. Normal item frames are exact item filters by default. Glow item frames are category filters by default, using vanilla and Fabric conventional item tags such as logs, planks, ores, ingots, foods, tools, dyes, and flowers. Glow frames also support broad location groups for overworld land, overworld ocean, nether, and end items.

When multiple chests match, exact framed chests win first, then category chests that already contain the same item, then sparse category chests, then mixed category chests. If no matching framed chest is available, golems use an unframed fallback chest. Golems also insert into existing stacks first and choose nearby empty slots to keep the same item grouped inside category chests.

Clients do not need to install this mod. It adds no blocks, items, screens, packets, or client entrypoints.

## Configuration

On first server start, the mod writes `config/smart-copper-golems.json`:

```json
{
  "transport": {
    "targetInteractionTime": 60,
    "transportedItemMaxStackSize": 16
  },
  "pathfinding": {
    "horizontalInteractionRange": 4,
    "verticalInteractionRange": 3
  },
  "sorting": {
    "exactFrameMatchingEnabled": true,
    "categoryFrameMatchingEnabled": true,
    "exactFrameTypes": [
      "item_frame"
    ],
    "categoryFrameTypes": [
      "glow_item_frame"
    ],
    "categoryChestSlotSortingEnabled": true
  },
  "debug": {
    "chatMessages": false,
    "chatMessageRange": 24,
    "fileMessages": false
  }
}
```

Frame type values are `item_frame`, `glow_item_frame`, or `any`.

The mod adds two glow item frame recipes:

- shapeless: 1 item frame plus 4 glowstone dust
- shapeless: 1 item frame plus 1 glowstone

For location categories, put a representative item in a glow frame. Examples: grass block or dirt for overworld land, kelp or prismarine for ocean, netherrack for nether, and end stone for the end.

Set `debug.chatMessages` to `true` while testing to print compact chest/frame routing decisions to nearby players' chat.  
Set `debug.fileMessages` to `true` to also write the same lines to `logs/golem-sort-debug.log` for easier copying.

## License

This mod is available under the CC0 license.
