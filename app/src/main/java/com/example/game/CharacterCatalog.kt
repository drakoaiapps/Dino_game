package com.example.game

import androidx.compose.ui.graphics.Color

/**
 * Per-character skins (65 unique skins across all 13 dinosaurs!)
 * Includes:
 *  - Original
 *  - Clássico P&B (tribute to Chrome Dino monochrome arcade style)
 *  - Toon Dandy (tribute to Dandy's World character palettes: Shelly, Astro, Vee, Sprout, Pebble, Dandy, etc.)
 *  - Arcade / Retrô (inspired by iconic retro/blocky games)
 *  - Escavação Exclusiva (unlocked ONLY via Shelly's Fossil Dig Minigame!)
 */
object CharacterCatalog {
    // 6 hard Mastery Missions per dinosaur (unlocked after Shelly's Future Ending!)
    fun masteryMissionsFor(dinoId: DinoSkinId): List<MasteryMissionDef> {
        val (dist, bosses, ducks, parries, smash, amber) = when (dinoId) {
            DinoSkinId.REXI -> intArrayOf(900, 4, 24, 6, 20, 500)
            DinoSkinId.DRAKOBLOXXER -> intArrayOf(1000, 5, 25, 8, 28, 550)
            DinoSkinId.VELOCE -> intArrayOf(1200, 4, 32, 7, 22, 520)
            DinoSkinId.TRICERA_STEEL -> intArrayOf(950, 5, 22, 8, 36, 560)
            DinoSkinId.BRACHI -> intArrayOf(1100, 6, 26, 9, 25, 600)
            DinoSkinId.STEGO_SOLAR -> intArrayOf(1000, 5, 28, 8, 26, 580)
            DinoSkinId.SPINO_THUNDER -> intArrayOf(1150, 6, 28, 10, 26, 600)
            DinoSkinId.ANKYLO_IRON -> intArrayOf(950, 6, 24, 9, 34, 600)
            DinoSkinId.PARA_ECHO -> intArrayOf(1100, 5, 30, 8, 24, 720)
            DinoSkinId.CARNO_BLAZE -> intArrayOf(1200, 5, 34, 8, 28, 580)
            DinoSkinId.THERI_CLAW -> intArrayOf(1100, 6, 26, 10, 32, 620)
            DinoSkinId.PACHY_RAM -> intArrayOf(1050, 5, 26, 9, 38, 600)
            DinoSkinId.ASTRO -> intArrayOf(1300, 7, 32, 12, 30, 750)
            DinoSkinId.DILO -> intArrayOf(950, 4, 26, 7, 22, 520)
            DinoSkinId.DIMETRO -> intArrayOf(1050, 5, 26, 8, 26, 580)
            DinoSkinId.KENTO -> intArrayOf(1100, 6, 26, 11, 28, 620)
            DinoSkinId.GIGA -> intArrayOf(1350, 8, 30, 12, 36, 780)
            DinoSkinId.RENO_CERATOPS -> intArrayOf(1100, 5, 26, 8, 34, 650)
            DinoSkinId.FROST_REX -> intArrayOf(1250, 6, 28, 10, 30, 700)
        }.let { MasteryTargets(it[0], it[1], it[2], it[3], it[4], it[5]) }

        return listOf(
            MasteryMissionDef(MasteryMetric.DISTANCE, "Corra ${dist}m no total com este dino", dist),
            MasteryMissionDef(MasteryMetric.BOSSES, "Derrote $bosses chefões com este dino", bosses),
            MasteryMissionDef(MasteryMetric.DUCKS, "Faça $ducks esquivas agachado", ducks),
            MasteryMissionDef(MasteryMetric.PARRIES, "Rebata $parries orbes (Parry)", parries),
            MasteryMissionDef(MasteryMetric.SMASH, "Quebre $smash árvores ou pedras", smash),
            MasteryMissionDef(MasteryMetric.AMBER, "Colete $amber de Âmbar com este dino", amber),
        )
    }

    private data class MasteryTargets(
        val dist: Int, val bosses: Int, val ducks: Int, val parries: Int, val smash: Int, val amber: Int,
    )

    fun masteredPerkFor(dinoId: DinoSkinId): MasteredPerkDef = when (dinoId) {
        DinoSkinId.DRAKOBLOXXER -> MasteredPerkDef(
            title = "Drakobloxxer Mestre 2008",
            description = "+1 Vida • Dash +22% • +30% Dano • Coroa & Aura Dourada",
            extraHearts = 1, dashBonus = 0.22f, amberBonus = 0.25f, damageBonus = 0.30f,
        )
        DinoSkinId.BRACHI, DinoSkinId.ANKYLO_IRON, DinoSkinId.FROST_REX -> MasteredPerkDef(
            title = "Titã Ancestral Mestre",
            description = "+2 Vidas • Dash +12% • +25% Âmbar • Coroa & Aura Dourada",
            extraHearts = 2, dashBonus = 0.12f, amberBonus = 0.25f, damageBonus = 0.20f,
        )
        DinoSkinId.PARA_ECHO, DinoSkinId.ASTRO, DinoSkinId.RENO_CERATOPS -> MasteredPerkDef(
            title = "Lenda Cósmica Mestre",
            description = "+1 Vida • Dash +18% • +40% Âmbar • Coroa & Aura Dourada",
            extraHearts = 1, dashBonus = 0.18f, amberBonus = 0.40f, damageBonus = 0.25f,
        )
        DinoSkinId.VELOCE, DinoSkinId.CARNO_BLAZE, DinoSkinId.GIGA -> MasteredPerkDef(
            title = "Predador Supremo Mestre",
            description = "+1 Vida • Dash +26% • +25% Âmbar • +28% Dano • Coroa",
            extraHearts = 1, dashBonus = 0.26f, amberBonus = 0.25f, damageBonus = 0.28f,
        )
        else -> MasteredPerkDef(
            title = "Versão Mestre Evoluída",
            description = "+1 Vida • Dash +18% • +25% Âmbar • +25% Dano • Coroa & Aura",
            extraHearts = 1, dashBonus = 0.18f, amberBonus = 0.25f, damageBonus = 0.25f,
        )
    }

    val skinsByDino: Map<DinoSkinId, List<CharacterSkinDef>> = buildMap {
        put(
            DinoSkinId.REXI,
            listOf(
                original(DinoSkinId.REXI, "Original", "Verde clássico do cânion", Color(0xFF2CE58B)),
                chromeClassic(DinoSkinId.REXI, "Clássico P&B", "Estilo Chrome Dino original"),
                skin(DinoSkinId.REXI, "rexi_dandy_shelly", "Shelly Fóssil", "DANDY'S WORLD", "Concha marrom-dourada e laço creme", 160, false,
                    Color(0xFFD6A86E), Color(0xFF8C5F32), Color(0xFFFFF1D6), Color(0xFFFFD84D), Color(0xFF3E2614)),
                skin(DinoSkinId.REXI, "rexi_pixel_arcade", "Arcade 8-Bit", "CLÁSSICO", "Verde fósforo de fliperama antigo", 130, false,
                    Color(0xFF32FF7E), Color(0xFF1B8A49), Color(0xFFD8FFE4), Color(0xFFFFF200), Color(0xFF0A2416)),
                skin(DinoSkinId.REXI, "rexi_dig_ichor", "Gota de Icor", "ESCAVAÇÃO", "Exclusiva • Tinta sombria brilhante", 0, true,
                    Color(0xFF1B1926), Color(0xFF0E0C14), Color(0xFFE8E4F0), Color(0xFF2CE6FF), Color(0xFFFF4688)),
            ),
        )
        put(
            DinoSkinId.DRAKOBLOXXER,
            listOf(
                original(DinoSkinId.DRAKOBLOXXER, "Clássico 2008", "Dragão vermelho original", Color(0xFFE82B2B)),
                chromeClassic(DinoSkinId.DRAKOBLOXXER, "Bloco P&B", "Estilo Dino Sem Internet"),
                skin(DinoSkinId.DRAKOBLOXXER, "drako_dandy_shrimpo", "Toon Furioso", "DANDY'S WORLD", "Inspirado no Shrimpo irritado!", 190, false,
                    Color(0xFFFF6D3F), Color(0xFFB53719), Color(0xFFFFE0CC), Color(0xFF363645), Color(0xFF2B0E0A)),
                skin(DinoSkinId.DRAKOBLOXXER, "drako_classic_blue", "Dragão Azul 2009", "BLOCOS", "Variante clássica azul-fogo retrô", 175, false,
                    Color(0xFF2979FF), Color(0xFF1342A3), Color(0xFF82D4FF), Color(0xFFFFC12B), Color(0xFF0C1B45)),
                skin(DinoSkinId.DRAKOBLOXXER, "drako_dig_gold", "Bloco Dourado", "ESCAVAÇÃO", "Exclusiva • Estátua lendária 24k", 0, true,
                    Color(0xFFFFC93C), Color(0xFFB87414), Color(0xFFFFF5CC), Color(0xFFFF4663), Color(0xFF3D2306)),
            ),
        )
        put(
            DinoSkinId.VELOCE,
            listOf(
                original(DinoSkinId.VELOCE, "Original", "Raptor ciano veloz", Color(0xFF28D8FF)),
                chromeClassic(DinoSkinId.VELOCE, "Pixel P&B", "Corredor monocromático"),
                skin(DinoSkinId.VELOCE, "veloce_dandy_vee", "Vee Neon", "DANDY'S WORLD", "Verde TV retrô futurista", 200, false,
                    Color(0xFF33E876), Color(0xFF1A6B3A), Color(0xFF1E2B24), Color(0xFF80FFAB), Color(0xFF0D2E1A)),
                skin(DinoSkinId.VELOCE, "veloce_ring_dash", "Ouriço Veloz", "ARCADE", "Azul turbo e sapatinho vermelho", 180, false,
                    Color(0xFF1C6BFF), Color(0xFF0E3A9E), Color(0xFFFFDFBA), Color(0xFFFF3838), Color(0xFF091B47)),
                skin(DinoSkinId.VELOCE, "veloce_dig_cyber", "Ciber-Raptor", "ESCAVAÇÃO", "Exclusiva • Circuito do futuro", 0, true,
                    Color(0xFF161E3B), Color(0xFF0D1124), Color(0xFF47F3FF), Color(0xFFFF3EC9), Color(0xFF2CE6FF)),
            ),
        )
        put(
            DinoSkinId.TRICERA_STEEL,
            listOf(
                original(DinoSkinId.TRICERA_STEEL, "Original", "Armadura azul-aço", Color(0xFF4F8BFF)),
                chromeClassic(DinoSkinId.TRICERA_STEEL, "Giz P&B", "Clássico preto e branco"),
                skin(DinoSkinId.TRICERA_STEEL, "tricera_dandy_pebble", "Pebble Pedrinha", "DANDY'S WORLD", "Pedrinha cinza fofa com laço", 210, false,
                    Color(0xFF9EA6B0), Color(0xFF5D6570), Color(0xFFE6EAF0), Color(0xFF6EC6FF), Color(0xFF262A30)),
                skin(DinoSkinId.TRICERA_STEEL, "tricera_copper_armor", "Guerreiro Bronze", "ARCADE", "Elmo antigo de batalha", 190, false,
                    Color(0xFFD98743), Color(0xFF87491C), Color(0xFFFFE5B8), Color(0xFF4CE8D2), Color(0xFF3B1D0A)),
                skin(DinoSkinId.TRICERA_STEEL, "tricera_dig_fossil", "Fóssil Real", "ESCAVAÇÃO", "Exclusiva • Ossos preservados", 0, true,
                    Color(0xFFF2E5C6), Color(0xFFAA926E), Color(0xFFFFFAF0), Color(0xFFFFB830), Color(0xFF3D2E1E)),
            ),
        )
        put(
            DinoSkinId.BRACHI,
            listOf(
                original(DinoSkinId.BRACHI, "Original", "Pescoço-longo verde", Color(0xFF53C9A3)),
                chromeClassic(DinoSkinId.BRACHI, "Desenho P&B", "Estilo caderno escolar"),
                skin(DinoSkinId.BRACHI, "brachi_dandy_sprout", "Sprout Morango", "DANDY'S WORLD", "Vermelho doce com folha verde", 220, false,
                    Color(0xFFFF5978), Color(0xFFB52B49), Color(0xFFFFE4EC), Color(0xFF4CE87D), Color(0xFF40101D)),
                skin(DinoSkinId.BRACHI, "brachi_sakura", "Cerejeira Zen", "ARCADE", "Pétalas rosas da primavera", 200, false,
                    Color(0xFFFFA8CC), Color(0xFFC45C8B), Color(0xFFFFF0F7), Color(0xFFFFE066), Color(0xFF4D1E34)),
                skin(DinoSkinId.BRACHI, "brachi_dig_emerald", "Jade Ancestral", "ESCAVAÇÃO", "Exclusiva • Pedra preciosa", 0, true,
                    Color(0xFF20F07A), Color(0xFF0C6B38), Color(0xFFD8FF7A), Color(0xFFFFE642), Color(0xFF0B2918)),
            ),
        )
        put(
            DinoSkinId.STEGO_SOLAR,
            listOf(
                original(DinoSkinId.STEGO_SOLAR, "Original", "Placas solares douradas", Color(0xFFFFAE2B)),
                chromeClassic(DinoSkinId.STEGO_SOLAR, "Jornal P&B", "Retrô sem internet"),
                skin(DinoSkinId.STEGO_SOLAR, "stego_dandy_brightney", "Brightney Luz", "DANDY'S WORLD", "Rosa-vinho com brilho de abajur", 220, false,
                    Color(0xFFE84F8A), Color(0xFF912450), Color(0xFFFFE0B5), Color(0xFFFFF066), Color(0xFF3A0E22)),
                skin(DinoSkinId.STEGO_SOLAR, "stego_prism", "Prismático", "ARCADE", "Placas vibrantes estilo fliperama", 210, false,
                    Color(0xFF538EFF), Color(0xFF2945A6), Color(0xFFE0F7FF), Color(0xFFFF46D4), Color(0xFF131D47)),
                skin(DinoSkinId.STEGO_SOLAR, "stego_dig_magma", "Núcleo Magma", "ESCAVAÇÃO", "Exclusiva • Lava incandescente", 0, true,
                    Color(0xFFFF4A2E), Color(0xFF4A1313), Color(0xFFFFD859), Color(0xFFFF9124), Color(0xFF2B0808)),
            ),
        )
        put(
            DinoSkinId.SPINO_THUNDER,
            listOf(
                original(DinoSkinId.SPINO_THUNDER, "Original", "Vela elétrica turquesa", Color(0xFF19E3B5)),
                chromeClassic(DinoSkinId.SPINO_THUNDER, "Clássico P&B", "Vela em preto e branco"),
                skin(DinoSkinId.SPINO_THUNDER, "spino_dandy_tisha", "Tisha Azul", "DANDY'S WORLD", "Azul-celeste limpo e brilhante", 230, false,
                    Color(0xFF63D2FF), Color(0xFF297FA8), Color(0xFFFFFFFF), Color(0xFF8CFFE1), Color(0xFF10344A)),
                skin(DinoSkinId.SPINO_THUNDER, "spino_ocean_pixel", "Tubarão Arcade", "ARCADE", "Escamas oceânicas neon", 215, false,
                    Color(0xFF2484FF), Color(0xFF133A78), Color(0xFFD6EFFF), Color(0xFFFFE642), Color(0xFF0A1D3D)),
                skin(DinoSkinId.SPINO_THUNDER, "spino_dig_storm", "Raio Cósmico", "ESCAVAÇÃO", "Exclusiva • Tempestade roxa", 0, true,
                    Color(0xFF7C3BFF), Color(0xFF2C106B), Color(0xFFE0D4FF), Color(0xFF38F8FF), Color(0xFF1D074A)),
            ),
        )
        put(
            DinoSkinId.ANKYLO_IRON,
            listOf(
                original(DinoSkinId.ANKYLO_IRON, "Original", "Carapaça de ferro", Color(0xFFA07558)),
                chromeClassic(DinoSkinId.ANKYLO_IRON, "Fóssil P&B", "Blindado monocromático"),
                skin(DinoSkinId.ANKYLO_IRON, "ankylo_dandy_boxten", "Boxten Caixa", "DANDY'S WORLD", "Lilás vintage de caixinha musical", 230, false,
                    Color(0xFFA87FFF), Color(0xFF5D3BA8), Color(0xFFF3EBFF), Color(0xFFFFCF4A), Color(0xFF2A184F)),
                skin(DinoSkinId.ANKYLO_IRON, "ankylo_turtle", "Casco Verde", "ARCADE", "Carapaça de herói clássico", 205, false,
                    Color(0xFF3BD158), Color(0xFF1E7531), Color(0xFFFFE599), Color(0xFFFF6B2B), Color(0xFF12361B)),
                skin(DinoSkinId.ANKYLO_IRON, "ankylo_dig_diamond", "Diamante Bruto", "ESCAVAÇÃO", "Exclusiva • Cristal indestrutível", 0, true,
                    Color(0xFF7DF0FF), Color(0xFF26829E), Color(0xFFFFFFFF), Color(0xFFFFD84D), Color(0xFF103C4A)),
            ),
        )
        put(
            DinoSkinId.PARA_ECHO,
            listOf(
                original(DinoSkinId.PARA_ECHO, "Original", "Crista rosa melódica", Color(0xFFFF7EB6)),
                chromeClassic(DinoSkinId.PARA_ECHO, "Vintage P&B", "Estilo desenho antigo"),
                skin(DinoSkinId.PARA_ECHO, "para_dandy_flutter", "Flutter Asa", "DANDY'S WORLD", "Rosa-violeta brilhante de borboleta", 240, false,
                    Color(0xFFD97AFF), Color(0xFF7E36A8), Color(0xFFFFEAF8), Color(0xFF45E6FF), Color(0xFF3A1352)),
                skin(DinoSkinId.PARA_ECHO, "para_golden_star", "Nota Dourada", "ARCADE", "Visual musical dourado", 220, false,
                    Color(0xFFFFC93C), Color(0xFFC47A14), Color(0xFFFFF8DB), Color(0xFFFF59A1), Color(0xFF4A2B05)),
                skin(DinoSkinId.PARA_ECHO, "para_dig_aurora", "Aurora Boreal", "ESCAVAÇÃO", "Exclusiva • Brilho do céu", 0, true,
                    Color(0xFF3BFFB5), Color(0xFF205E8C), Color(0xFFECFFFA), Color(0xFFFF88E8), Color(0xFF0E2940)),
            ),
        )
        put(
            DinoSkinId.CARNO_BLAZE,
            listOf(
                original(DinoSkinId.CARNO_BLAZE, "Original", "Touro flamejante", Color(0xFFFF5B2E)),
                chromeClassic(DinoSkinId.CARNO_BLAZE, "Sombra P&B", "Estilo clássico escuro"),
                skin(DinoSkinId.CARNO_BLAZE, "carno_dandy_dandy", "Dandy Arco-Íris", "DANDY'S WORLD", "Pétalas coloridas do anfitrião!", 260, false,
                    Color(0xFF4DE07A), Color(0xFF1F7A4D), Color(0xFFFFF4CC), Color(0xFFFF4688), Color(0xFF163B25)),
                skin(DinoSkinId.CARNO_BLAZE, "carno_inferno", "Fogo Azul", "ARCADE", "Chama azul super quente", 240, false,
                    Color(0xFF2BB8FF), Color(0xFF144E94), Color(0xFFD6F5FF), Color(0xFFFFE642), Color(0xFF0B2445)),
                skin(DinoSkinId.CARNO_BLAZE, "carno_dig_obsidian", "Obsidiana Viva", "ESCAVAÇÃO", "Exclusiva • Pedra vulcânica", 0, true,
                    Color(0xFF332640), Color(0xFF1A1224), Color(0xFFFF7A3B), Color(0xFFFFDF47), Color(0xFFFF4663)),
            ),
        )
        put(
            DinoSkinId.THERI_CLAW,
            listOf(
                original(DinoSkinId.THERI_CLAW, "Original", "Garras de foice verde", Color(0xFF9DE046)),
                chromeClassic(DinoSkinId.THERI_CLAW, "Tinta P&B", "Visual preto e branco"),
                skin(DinoSkinId.THERI_CLAW, "theri_dandy_goob", "Goob Felpudo", "DANDY'S WORLD", "Creme fofo com garras azul e vermelha", 250, false,
                    Color(0xFFF5D8AE), Color(0xFFB58C5A), Color(0xFFFFF6E8), Color(0xFFFF4663), Color(0xFF473019)),
                skin(DinoSkinId.THERI_CLAW, "theri_samurai", "Lâmina Carmim", "ARCADE", "Armadura vermelha samurai", 245, false,
                    Color(0xFFD93838), Color(0xFF7D1919), Color(0xFFFFE5E5), Color(0xFFFFD84D), Color(0xFF360B0B)),
                skin(DinoSkinId.THERI_CLAW, "theri_dig_frost", "Foice Glacial", "ESCAVAÇÃO", "Exclusiva • Gelo eterno", 0, true,
                    Color(0xFF8BE2FF), Color(0xFF3A7CA5), Color(0xFFFFFFFF), Color(0xFFB56BFF), Color(0xFF16354D)),
            ),
        )
        put(
            DinoSkinId.PACHY_RAM,
            listOf(
                original(DinoSkinId.PACHY_RAM, "Original", "Crânio blindado roxo", Color(0xFF8C72FF)),
                chromeClassic(DinoSkinId.PACHY_RAM, "Clássico P&B", "Ariete monocromático"),
                skin(DinoSkinId.PACHY_RAM, "pachy_dandy_cosmo", "Cosmo Doce", "DANDY'S WORLD", "Chocolate com confeitos coloridos", 250, false,
                    Color(0xFF7A4B32), Color(0xFF472818), Color(0xFFF5E3D0), Color(0xFFFF80D4), Color(0xFF2B160B)),
                skin(DinoSkinId.PACHY_RAM, "pachy_steel_ball", "Titã Metálico", "ARCADE", "Capacete dourado invencível", 245, false,
                    Color(0xFF8BA3B8), Color(0xFF495D70), Color(0xFFEBF4FA), Color(0xFFFFB830), Color(0xFF212D38)),
                skin(DinoSkinId.PACHY_RAM, "pachy_dig_amber", "Âmbar Sólido", "ESCAVAÇÃO", "Exclusiva • Energia fóssil", 0, true,
                    Color(0xFFFFB82E), Color(0xFFB06010), Color(0xFFFFF3C4), Color(0xFFFF5E2B), Color(0xFF3D2105)),
            ),
        )
        put(
            DinoSkinId.ASTRO,
            listOf(
                original(DinoSkinId.ASTRO, "Original", "Alossauro cósmico", Color(0xFFB56BFF)),
                chromeClassic(DinoSkinId.ASTRO, "Estrela P&B", "Sem cor estilo antigo"),
                skin(DinoSkinId.ASTRO, "astro_dandy_astro", "Astro Estelar", "DANDY'S WORLD", "Azul-noite com lua crescente!", 280, false,
                    Color(0xFF5375E8), Color(0xFF233273), Color(0xFFD6E6FF), Color(0xFFFFF073), Color(0xFF0E163B)),
                skin(DinoSkinId.ASTRO, "astro_supernova", "Supernova Solar", "ARCADE", "Fogo estelar radiante", 270, false,
                    Color(0xFFFF882B), Color(0xFF9E2C1B), Color(0xFFFFF5CC), Color(0xFF45E6FF), Color(0xFF421008)),
                skin(DinoSkinId.ASTRO, "astro_dig_future", "Futuro da Shelly", "ESCAVAÇÃO", "Exclusiva • Portal ano 3042", 0, true,
                    Color(0xFF6B2CFF), Color(0xFF240D5E), Color(0xFFFFD35C), Color(0xFF38F8FF), Color(0xFFFF9AF4)),
                futureSkin(DinoSkinId.ASTRO, "astro_3042", "Crono-Alo 3042", "FUTURO 3042", "Armadura quântica de salto temporal", 550,
                    Color(0xFF38F8FF), Color(0xFF15347A), Color(0xFFE0FCFF), Color(0xFFFF46D4)),
            ),
        )
        put(
            DinoSkinId.DILO,
            listOf(
                original(DinoSkinId.DILO, "Original", "Gola verde fluorescente", Color(0xFF4BE84D)),
                chromeClassic(DinoSkinId.DILO, "Clássico P&B", "Gola monocromática"),
                skin(DinoSkinId.DILO, "dilo_dandy_scraps", "Scraps Gatinha", "DANDY'S WORLD", "Creme pastel com orelhas de papel", 210, false,
                    Color(0xFFFFE5B5), Color(0xFFD49E5A), Color(0xFFFFFFFF), Color(0xFFFF6E7A), Color(0xFF4A2E14)),
                skin(DinoSkinId.DILO, "dilo_neon_toxic", "Ácido Arcade", "ARCADE", "Roxo e verde radioativo", 190, false,
                    Color(0xFF8CFF38), Color(0xFF4A1985), Color(0xFFEFFFBA), Color(0xFFFF38D1), Color(0xFF1B0936)),
                skin(DinoSkinId.DILO, "dilo_dig_amber", "Veneno Fóssil", "ESCAVAÇÃO", "Exclusiva • Resina ácida", 0, true,
                    Color(0xFFFFAE2B), Color(0xFF6E3B08), Color(0xFFFFF5CC), Color(0xFF47FF66), Color(0xFF2B1702)),
                christmasSkin(DinoSkinId.DILO, "dilo_xmas_mint", "Duende Hortelã", "NATAL", "Verde natalino e laço vermelho", 280, 14,
                    Color(0xFF2CE58B), Color(0xFF156E42), Color(0xFFFFFFFF), Color(0xFFFF3855)),
            ),
        )
        put(
            DinoSkinId.DIMETRO,
            listOf(
                original(DinoSkinId.DIMETRO, "Original", "Vela flamejante do Permiano", Color(0xFFFF6D38)),
                chromeClassic(DinoSkinId.DIMETRO, "Fóssil P&B", "Vela retrô sem internet"),
                skin(DinoSkinId.DIMETRO, "dimetro_dandy_finn", "Finn Aquário", "DANDY'S WORLD", "Azul-marinho e vela de ondas!", 225, false,
                    Color(0xFF3DA5FF), Color(0xFF1B4F9E), Color(0xFFE3F5FF), Color(0xFFFFD84D), Color(0xFF0A2247)),
                skin(DinoSkinId.DIMETRO, "dimetro_solar", "Vela Solar", "ARCADE", "Ouro brilhante de meio-dia", 205, false,
                    Color(0xFFFFC93C), Color(0xFFB35D12), Color(0xFFFFFAD1), Color(0xFFFF4663), Color(0xFF3D1D06)),
                skin(DinoSkinId.DIMETRO, "dimetro_dig_crystal", "Vela Cristal", "ESCAVAÇÃO", "Exclusiva • Quartzo rosa", 0, true,
                    Color(0xFFFF7EB6), Color(0xFF8C2960), Color(0xFFFFEBF5), Color(0xFF38F8FF), Color(0xFF330C23)),
                futureSkin(DinoSkinId.DIMETRO, "dimetro_3042", "Reator Vela 3042", "FUTURO 3042", "Vela solar holográfica do futuro", 460,
                    Color(0xFF538EFF), Color(0xFF18245E), Color(0xFFD6F5FF), Color(0xFF38F8FF)),
            ),
        )
        put(
            DinoSkinId.KENTO,
            listOf(
                original(DinoSkinId.KENTO, "Original", "Espinhos turquesa e laranja", Color(0xFF39D99B)),
                chromeClassic(DinoSkinId.KENTO, "Cinzel P&B", "Espinhos monocromáticos"),
                skin(DinoSkinId.KENTO, "kento_dandy_toodles", "Toodles Bola 8", "DANDY'S WORLD", "Escuro estiloso com número branco!", 240, false,
                    Color(0xFF2B2D38), Color(0xFF14151C), Color(0xFFFFFFFF), Color(0xFF2CE6FF), Color(0xFF08090D)),
                skin(DinoSkinId.KENTO, "kento_crimson", "Cavaleiro Rubi", "ARCADE", "Espinhos dourados em armadura rubi", 230, false,
                    Color(0xFFD93848), Color(0xFF701420), Color(0xFFFFE6E9), Color(0xFFFFD84D), Color(0xFF2E070D)),
                skin(DinoSkinId.KENTO, "kento_dig_gold", "Espinho 24k", "ESCAVAÇÃO", "Exclusiva • Ouro pré-histórico", 0, true,
                    Color(0xFFFFC93C), Color(0xFF9C5E0E), Color(0xFFFFF8DB), Color(0xFF2CE6FF), Color(0xFF3D2303)),
                christmasSkin(DinoSkinId.KENTO, "kento_xmas_holly", "Azevinho Real", "NATAL", "Espinhos nevados e guirlanda!", 320, 18,
                    Color(0xFF208A45), Color(0xFF0E4722), Color(0xFFFFFFFF), Color(0xFFFF3855)),
            ),
        )
        put(
            DinoSkinId.GIGA,
            listOf(
                original(DinoSkinId.GIGA, "Original", "Rei rubi da Patagônia", Color(0xFFD93848)),
                chromeClassic(DinoSkinId.GIGA, "Titã P&B", "Monólito preto e branco"),
                skin(DinoSkinId.GIGA, "giga_dandy_rodger", "Rodger Lupa", "DANDY'S WORLD", "Terno elegante azul e lupa dourada", 290, false,
                    Color(0xFF334982), Color(0xFF192447), Color(0xFFE6EEFF), Color(0xFFFFD84D), Color(0xFF0A1024)),
                skin(DinoSkinId.GIGA, "giga_obsidian", "Rei Obsidiana", "ARCADE", "Fogo roxo e garras vulcânicas", 280, false,
                    Color(0xFF42215E), Color(0xFF1D0D2E), Color(0xFFFFA84D), Color(0xFFFF3863), Color(0xFF0D0417)),
                skin(DinoSkinId.GIGA, "giga_dig_comet", "Alfa Estelar", "ESCAVAÇÃO", "Exclusiva • Fera de meteoro", 0, true,
                    Color(0xFF2CE6FF), Color(0xFF144B82), Color(0xFFFFFFFF), Color(0xFFFFC93C), Color(0xFF0A1E3B)),
                futureSkin(DinoSkinId.GIGA, "giga_3042", "Mecha-Giga 3042", "FUTURO 3042", "Predador cibernético do ano 3042", 620,
                    Color(0xFFFF3EC9), Color(0xFF3D0E42), Color(0xFFDCF8FF), Color(0xFF38F8FF)),
            ),
        )
        put(
            DinoSkinId.RENO_CERATOPS,
            listOf(
                original(DinoSkinId.RENO_CERATOPS, "Reno Clássico", "Chifres luminosos de natal", Color(0xFFBA7543)),
                christmasSkin(DinoSkinId.RENO_CERATOPS, "reno_golden_bell", "Sino Dourado", "NATAL", "Chifres banhados a ouro festivo", 340, 20,
                    Color(0xFFFFC93C), Color(0xFFA86414), Color(0xFFFFF8E0), Color(0xFFFF3855)),
                christmasSkin(DinoSkinId.RENO_CERATOPS, "reno_candy_cane", "Bengala Doce", "NATAL", "Branco neve com faixas vermelhas!", 360, 22,
                    Color(0xFFFFFFFF), Color(0xFFFF3855), Color(0xFFFFEBEB), Color(0xFF2CE58B)),
            ),
        )
        put(
            DinoSkinId.FROST_REX,
            listOf(
                original(DinoSkinId.FROST_REX, "Rex Glacial", "Gelo e gorro natalino", Color(0xFF5CE1FF)),
                christmasSkin(DinoSkinId.FROST_REX, "frost_santa_rex", "Papai Rex", "NATAL", "Traje clássico vermelho e barba de neve!", 420, 26,
                    Color(0xFFD92B3E), Color(0xFF7D111E), Color(0xFFFFFFFF), Color(0xFFFFD84D)),
                christmasSkin(DinoSkinId.FROST_REX, "frost_aurora_king", "Aurora Polar", "NATAL", "Brilho esmeralda das noites de dezembro", 440, 28,
                    Color(0xFF2CE58B), Color(0xFF14596B), Color(0xFFE0FFFF), Color(0xFFFFD84D)),
            ),
        )
    }

    // Add bonus Christmas & Future 3042 skins to original fan-favorite dinos!
    private val extraSeasonalAndSecret: Map<DinoSkinId, List<CharacterSkinDef>> = mapOf(
        DinoSkinId.REXI to listOf(
            christmasSkin(DinoSkinId.REXI, "rexi_xmas_gift", "Rexi Natalino", "NATAL", "Pulôver vermelho e cachecol verde!", 260, 12,
                Color(0xFFD93848), Color(0xFF821824), Color(0xFFFFF2E6), Color(0xFF2CE58B)),
            futureSkin(DinoSkinId.REXI, "rexi_3042", "Rexi 3042", "FUTURO 3042", "Visor holográfico do futuro da Shelly", 420,
                Color(0xFF2CE6FF), Color(0xFF103966), Color(0xFFE6FCFF), Color(0xFFFF46D4)),
        ),
        DinoSkinId.DRAKOBLOXXER to listOf(
            christmasSkin(DinoSkinId.DRAKOBLOXXER, "drako_xmas_krampus", "Bloco Festivo", "NATAL", "Blocos de presente de Dezembro!", 320, 16,
                Color(0xFF2CE58B), Color(0xFF146E3F), Color(0xFFFFD84D), Color(0xFFFF3855)),
            futureSkin(DinoSkinId.DRAKOBLOXXER, "drako_3042", "Voxel 3042", "FUTURO 3042", "Blocos digitais quânticos!", 520,
                Color(0xFF7C3BFF), Color(0xFF2A0E5C), Color(0xFF38F8FF), Color(0xFFFFC93C)),
        ),
    )

    val allSkins: List<CharacterSkinDef> =
        (skinsByDino.keys + extraSeasonalAndSecret.keys).distinct().flatMap { dinoId ->
            skinsByDino[dinoId].orEmpty() + extraSeasonalAndSecret[dinoId].orEmpty()
        }
    val skinMap: Map<String, CharacterSkinDef> = allSkins.associateBy { it.id }
    val digOnlySkins: List<CharacterSkinDef> = allSkins.filter { it.digOnly }

    fun skinsFor(dinoId: DinoSkinId): List<CharacterSkinDef> =
        skinsByDino[dinoId].orEmpty() + extraSeasonalAndSecret[dinoId].orEmpty()

    fun visibleSkinsFor(dinoId: DinoSkinId, save: PlayerSaveData): List<CharacterSkinDef> {
        val decActive = ChristmasEvent.isActive()
        return skinsFor(dinoId).filter { s ->
            val okFuture = !s.secretFutureOnly || save.secretMillionMetersReached
            val okXmas = !s.christmasOnly || decActive || save.isCharacterSkinUnlocked(dinoId, s.id)
            okFuture && okXmas
        }
    }

    fun resolveSkin(save: PlayerSaveData, dinoId: DinoSkinId): CharacterSkinDef? {
        val id = save.activeCharacterSkinId(dinoId)
        val def = skinMap[id] ?: return null
        return if (def.id.endsWith("_original")) null else def
    }

    private fun original(dinoId: DinoSkinId, name: String, subtitle: String, preview: Color) =
        CharacterSkinDef(
            id = "${dinoId.name.lowercase()}_original",
            dinoId = dinoId,
            name = name,
            themeTag = "ORIGINAL",
            subtitle = subtitle,
            cost = 0,
            digOnly = false,
            primaryOverride = null,
            secondaryOverride = null,
            bellyOverride = null,
            accentOverride = null,
            previewColor = preview,
        )

    private fun chromeClassic(dinoId: DinoSkinId, name: String, subtitle: String) =
        CharacterSkinDef(
            id = "${dinoId.name.lowercase()}_chrome_bw",
            dinoId = dinoId,
            name = name,
            themeTag = "CLÁSSICO P&B",
            subtitle = subtitle,
            cost = 220,
            digOnly = false,
            primaryOverride = Color(0xFF545454),
            secondaryOverride = Color(0xFF2E2E2E),
            bellyOverride = Color(0xFFE6E6E6),
            accentOverride = Color(0xFFFFFFFF),
            outlineOverride = Color(0xFF141414),
            previewColor = Color(0xFFE6E6E6),
            isMonochromeClassic = true,
        )

    private fun skin(
        dinoId: DinoSkinId,
        id: String,
        name: String,
        tag: String,
        subtitle: String,
        cost: Int,
        digOnly: Boolean,
        primary: Color,
        secondary: Color,
        belly: Color,
        accent: Color,
        outline: Color,
    ) = CharacterSkinDef(
        id = id,
        dinoId = dinoId,
        name = name,
        themeTag = tag,
        subtitle = subtitle,
        cost = if (digOnly) 0 else cost * 2,
        digOnly = digOnly,
        primaryOverride = primary,
        secondaryOverride = secondary,
        bellyOverride = belly,
        accentOverride = accent,
        outlineOverride = outline,
        previewColor = primary,
    )

    private fun christmasSkin(
        dinoId: DinoSkinId,
        id: String,
        name: String,
        tag: String,
        subtitle: String,
        amberCost: Int,
        starCost: Int,
        primary: Color,
        secondary: Color,
        belly: Color,
        accent: Color,
    ) = CharacterSkinDef(
        id = id,
        dinoId = dinoId,
        name = name,
        themeTag = tag,
        subtitle = subtitle,
        cost = amberCost,
        christmasCost = starCost,
        digOnly = false,
        christmasOnly = true,
        primaryOverride = primary,
        secondaryOverride = secondary,
        bellyOverride = belly,
        accentOverride = accent,
        outlineOverride = Color(0xFF1A0D12),
        previewColor = primary,
    )

    private fun futureSkin(
        dinoId: DinoSkinId,
        id: String,
        name: String,
        tag: String,
        subtitle: String,
        amberCost: Int,
        primary: Color,
        secondary: Color,
        belly: Color,
        accent: Color,
    ) = CharacterSkinDef(
        id = id,
        dinoId = dinoId,
        name = name,
        themeTag = tag,
        subtitle = subtitle,
        cost = amberCost,
        secretFutureOnly = true,
        primaryOverride = primary,
        secondaryOverride = secondary,
        bellyOverride = belly,
        accentOverride = accent,
        outlineOverride = Color(0xFF0A1436),
        previewColor = primary,
    )
}
