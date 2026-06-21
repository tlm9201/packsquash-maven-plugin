# packsquash-maven-plugin

### Description
A Maven plugin to invoke [PackSquash](https://github.com/ComunidadAylas/PackSquash) during compilation.

### Motivation
Many Minecraft servers/networks use server resource packs. Often, these servers have a monorepo structure that use Apache Maven. This plugin allows a resource pack to be processed by PackSquash as part of the compilation step, all within a `pom` file.

### Usage
See [src/it/simple](src/it/simple).

### Acknowledgements
* [PackSquash](https://github.com/ComunidadAylas/PackSquash) - the tool.
* [frontend-maven-plugin](https://github.com/eirslett/frontend-maven-plugin) - I have not written a Maven plugin before. I used this project as a good reference.

### License
MIT - see [LICENSE](LICENSE)