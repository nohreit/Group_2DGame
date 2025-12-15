certain rooms dont spawn me on floors. find a way to automatically spawn me on a floor everytime i go to a new room

## @thierno
* Reorganized the project structure. Now all the assets are in the `res 📁` folder.
* In the `res 📁` we have `images 📁`, `maps 📁` and `tilesets 📁`
  * `images` contains all sprites that will be loaded in the game (backgrounds, characters, decorations, blocks, etc.)
  * `maps` contains `JSON` files of all the maps built. Within those files we have sources path to the `images` we will <br/>
  be loading, layers and 2d arrays for the sprites placements.
  * `tilesets` like maps has `JSON` containing metadata to the sources of other assets (oak_wood_tileset, decorations, etc.)
* The json files are generated using `Tiled` a tool that will help design the maps for the games easier.
* `TiledMapLoader.java` will be removed on the next update/push since it was used for testing purpose.
* Next I will update some of my code to take the collision into account and have the character/player be in the maps.