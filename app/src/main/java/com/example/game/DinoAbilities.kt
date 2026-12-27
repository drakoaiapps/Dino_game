package com.example.game

import java.util.Calendar

object ChristmasEvent {
    fun isActive(cal: Calendar = Calendar.getInstance()): Boolean =
        cal.get(Calendar.MONTH) == Calendar.DECEMBER

    fun daysRemaining(cal: Calendar = Calendar.getInstance()): Int {
        if (!isActive(cal)) return 0
        return (31 - cal.get(Calendar.DAY_OF_MONTH)).coerceAtLeast(0)
    }

    fun badgeText(cal: Calendar = Calendar.getInstance()): String {
        val rem = daysRemaining(cal)
        return if (rem <= 0) "ÚLTIMO DIA (31/12)!" else "ATÉ 31/12 • RESTAM ${rem}D"
    }
}

enum class PowerPreviewStyle {
    ROAR_NOVA,
    BLOCK_BREATH,
    LIGHTNING_DASH,
    HORN_SMASH,
    TITAN_HEAL,
    SOLAR_FLARE,
    STORM_FLIGHT,
    LOW_CARAPACE,
    AMBER_PULSE,
    BLAZE_SLIDE,
    CLAW_SLASH,
    CRANIAL_METEOR,
    COSMIC_COMET,
    ACID_SPIT,
    HEAT_FIN,
    SPIKE_COUNTER,
    APEX_CRUSH,
    CHRISTMAS_GIFT,
    FROST_NOVA,
}

data class DinoAbilityDef(
    val dinoId: DinoSkinId,
    val passiveTitle: String,
    val passiveDesc: String,
    val furyTitle: String,
    val furyDesc: String,
    val loreStory: String,
    val previewStyle: PowerPreviewStyle,
)

object DinoAbilities {
    val all: List<DinoAbilityDef> = listOf(
        DinoAbilityDef(
            dinoId = DinoSkinId.REXI,
            passiveTitle = "Instinto de Caça",
            passiveDesc = "Todo chefe ou pedra destruída enche +18% de Fúria extra e o pulo é super preciso.",
            furyTitle = "Rugido Alfa",
            furyDesc = "Ao atingir 100% de Fúria: solta um rugido que limpa os projéteis e lança 3 rajadas douradas!",
            loreStory = "O primeiro parceiro de Shelly na floresta pré-histórica. Apesar de parecer um T-Rex comum, Rexi sente vibrações temporais antes de qualquer aparelho!",
            previewStyle = PowerPreviewStyle.ROAR_NOVA,
        ),
        DinoAbilityDef(
            dinoId = DinoSkinId.DRAKOBLOXXER,
            passiveTitle = "Sopro de Blocos 2008",
            passiveDesc = "Começa com Sopro Duplo de Blocos e ganha +20% de dano contra chefes.",
            furyTitle = "Chuva de Tijolos",
            furyDesc = "Em 100% de Fúria: dispara um leque de 5 blocos flamejantes que destroem pedras e ferem chefes!",
            loreStory = "Ninguém sabe como uma criatura feita de blocos vermelhos surgiu no Cretáceo. Shelly suspeita que veio de outra dimensão quadrada!",
            previewStyle = PowerPreviewStyle.BLOCK_BREATH,
        ),
        DinoAbilityDef(
            dinoId = DinoSkinId.VELOCE,
            passiveTitle = "Reflexo Supersônico",
            passiveDesc = "Dash recarrega +18% mais rápido e deixar um obstáculo passar raspando carrega +12% Fúria.",
            furyTitle = "Tempestade de Cortes",
            furyDesc = "Em 100% de Fúria: zera a recarga do Dash e dispara cortes turquesa velozes a cada salto!",
            loreStory = "Rápido o bastante para correr ao lado de trovões. Os sensores de Shelly mal conseguem fotografar Veloce em velocidade máxima.",
            previewStyle = PowerPreviewStyle.LIGHTNING_DASH,
        ),
        DinoAbilityDef(
            dinoId = DinoSkinId.TRICERA_STEEL,
            passiveTitle = "Chifres Imparáveis",
            passiveDesc = "Quebra árvores, pilhas de barris e caixas AUTOMATICAMENTE só de encostar, sem gastar Dash!",
            furyTitle = "Ariete Blindado",
            furyDesc = "Em 100% de Fúria: cria um escudo metálico e dispara uma onda de choque que quebra obstáculos à frente!",
            loreStory = "Seu escudo craniano contém minério meteórico natural. Troncos gigantes viram serragem antes mesmo de Tricera-Aço pisar no freio.",
            previewStyle = PowerPreviewStyle.HORN_SMASH,
        ),
        DinoAbilityDef(
            dinoId = DinoSkinId.BRACHI,
            passiveTitle = "Gigante Benevolente",
            passiveDesc = "Começa com +2 Corações extras e atrai corações e âmbar próximos com aura calma.",
            furyTitle = "Coração da Manada",
            furyDesc = "Em 100% de Fúria: cura +1 Coração perdido (ou concede +25 Âmbar se cheio) e cria escudo!",
            loreStory = "O mais alto guardião dos vales verdes. Quando o chão treme, os filhotes se abrigam sob as patas pacientes do Braqui-Solar.",
            previewStyle = PowerPreviewStyle.TITAN_HEAL,
        ),
        DinoAbilityDef(
            dinoId = DinoSkinId.STEGO_SOLAR,
            passiveTitle = "Placas Solares",
            passiveDesc = "Solta brasas flamejantes ao pular e recarrega Escudo +20% mais rápido sob o sol.",
            furyTitle = "Erupção Dorsal",
            furyDesc = "Em 100% de Fúria: todas as placas disparam um arco de 4 brasas solares teleguiadas no chefe!",
            loreStory = "Suas placas nas costas funcionam como painéis solares orgânicos, armazenando calor jurássico para disparar em emergências.",
            previewStyle = PowerPreviewStyle.SOLAR_FLARE,
        ),
        DinoAbilityDef(
            dinoId = DinoSkinId.SPINO_THUNDER,
            passiveTitle = "Vela dos Mares",
            passiveDesc = "Possui +1 Pulo Aéreo garantido e ganha velocidade extra ao atravessar poças.",
            furyTitle = "Maremoto Elétrico",
            furyDesc = "Em 100% de Fúria: eletrifica o ar ao redor e rebate automaticamente orbes de chefes por 6s!",
            loreStory = "Caçador anfíbio que dorme perto de cachoeiras carregadas por raios. Sua vela dorsal brilha segundos antes de cada relâmpago.",
            previewStyle = PowerPreviewStyle.STORM_FLIGHT,
        ),
        DinoAbilityDef(
            dinoId = DinoSkinId.ANKYLO_IRON,
            passiveTitle = "Carapaça Baixa",
            passiveDesc = "Perfil blindado ultra-baixo: passa direto por baixo de perigos aéreos SEM precisar agachar!",
            furyTitle = "Bastião Inquebrável",
            furyDesc = "Em 100% de Fúria: reativa seu Escudo de Obsidiana na hora e dá uma marretada sísmica frontal!",
            loreStory = "Construído como uma fortaleza viva sobre quatro patas. Até pterossauros desistem de tentar acertar suas costas de ferro.",
            previewStyle = PowerPreviewStyle.LOW_CARAPACE,
        ),
        DinoAbilityDef(
            dinoId = DinoSkinId.PARA_ECHO,
            passiveTitle = "Eco Dourado",
            passiveDesc = "Ímã Pré-Histórico ativo desde o início e +30% de Âmbar em toda a corrida.",
            furyTitle = "Sinfonia de Âmbar",
            furyDesc = "Em 100% de Fúria: transforma a pista com notas sonoras e faz chover 8 Âmbares grandes!",
            loreStory = "Sua crista oca funciona como uma trombeta pré-histórica cujo som faz até o âmbar oculto ressoar no solo.",
            previewStyle = PowerPreviewStyle.AMBER_PULSE,
        ),
        DinoAbilityDef(
            dinoId = DinoSkinId.CARNO_BLAZE,
            passiveTitle = "Deslize Vulcânico",
            passiveDesc = "Agachar dá turbo instantâneo e seu Dash deixa rastro de fogo +16% mais frequente.",
            furyTitle = "Investida Magma",
            furyDesc = "Em 100% de Fúria: dispara um torpedão flamejante contínuo e dobra pontos de combo!",
            loreStory = "Veloz e teimoso como um touro em chamas. Seus chifres aquecem tanto na corrida que derretem poças de piche no caminho.",
            previewStyle = PowerPreviewStyle.BLAZE_SLIDE,
        ),
        DinoAbilityDef(
            dinoId = DinoSkinId.THERI_CLAW,
            passiveTitle = "Garras Cortantes",
            passiveDesc = "Lâmina de Dash Nv.2 desde o começo e +15% de dano em todos os chefes.",
            furyTitle = "Dança das Foices",
            furyDesc = "Em 100% de Fúria: lança 4 lâminas crescentes gigantes que cortam obstáculos e chefes!",
            loreStory = "Suas garras gigantes pareciam assustadoras à primeira vista, mas Shelly descobriu que ele as usa com precisão cirúrgica.",
            previewStyle = PowerPreviewStyle.CLAW_SLASH,
        ),
        DinoAbilityDef(
            dinoId = DinoSkinId.PACHY_RAM,
            passiveTitle = "Crânio Meteoro",
            passiveDesc = "Meteorada livre no ar e onda sísmica reforçada a cada 2s contra pedras e chefes.",
            furyTitle = "Impacto Planetário",
            furyDesc = "Em 100% de Fúria: envia um grande meteoro ciano-dourado que estremece a arena do chefe!",
            loreStory = "Sua cúpula óssea absorve choques que nocauteariam um mamute. Adora disputar cabeçadas amistosas contra rochedos.",
            previewStyle = PowerPreviewStyle.CRANIAL_METEOR,
        ),
        DinoAbilityDef(
            dinoId = DinoSkinId.ASTRO,
            passiveTitle = "Cometa do Abismo",
            passiveDesc = "Chama Cometas Ancestrais automaticamente e rende +35% de Âmbar cósmico.",
            furyTitle = "Constelação Alfa",
            furyDesc = "Em 100% de Fúria: invoca 3 cometas teleguiados simultâneos direto no ponto fraco do chefe!",
            loreStory = "Visto apenas sob céus estrelados. Suas escamas refletem constelações que ainda nem existiam naquela era.",
            previewStyle = PowerPreviewStyle.COSMIC_COMET,
        ),
        DinoAbilityDef(
            dinoId = DinoSkinId.DILO,
            passiveTitle = "Cuspe Ácido",
            passiveDesc = "Dispara um jato ácido leve a cada 3.2s que corrói pedras e envenena chefes!",
            furyTitle = "Tempestade de Gola",
            furyDesc = "Em 100% de Fúria: abre a gola fluorescente e lança um leque de 5 dardos venenosos!",
            loreStory = "Sempre curioso e saltitante. Quando abre sua gola brilhante, até os predadores maiores mantêm distância segura.",
            previewStyle = PowerPreviewStyle.ACID_SPIT,
        ),
        DinoAbilityDef(
            dinoId = DinoSkinId.DIMETRO,
            passiveTitle = "Vela Térmica",
            passiveDesc = "Sua vela dorsal aquece a Fúria +22% mais rápido e gera +15% Âmbar.",
            furyTitle = "Onda Escaldante",
            furyDesc = "Em 100% de Fúria: libera uma onda de calor que derrete projéteis e lança 3 brasas!",
            loreStory = "Um sinápsida veterano do Permiano que sobreviveu a todas as mudanças climáticas usando sua enorme vela dorsal.",
            previewStyle = PowerPreviewStyle.HEAT_FIN,
        ),
        DinoAbilityDef(
            dinoId = DinoSkinId.KENTO,
            passiveTitle = "Armadura Espinhosa",
            passiveDesc = "Espinhos nos ombros: ao rebater orbes ou usar Escudo, dispara espinhos perfurantes!",
            furyTitle = "Salva de Espinhos",
            furyDesc = "Em 100% de Fúria: gira a cauda e dispara 5 espinhos metálicos contra chefes e barris!",
            loreStory = "Parente ágil do Estegossauro, famoso por proteger os caminhos montanhosos com seus longos espinhos nos ombros.",
            previewStyle = PowerPreviewStyle.SPIKE_COUNTER,
        ),
        DinoAbilityDef(
            dinoId = DinoSkinId.GIGA,
            passiveTitle = "Soberania do Rei",
            passiveDesc = "Presença colossal: +25% de dano em chefes e Dash corta obstáculos sem perder embalo.",
            furyTitle = "Frenesi Alfa",
            furyDesc = "Em 100% de Fúria: entra em Frenesi massivo, limpa a tela e dispara 4 presas de choque!",
            loreStory = "Maior e mais implacável que qualquer rival dos cânions. Seu rugido faz árvores antigas tremerem no horizonte.",
            previewStyle = PowerPreviewStyle.APEX_CRUSH,
        ),
        DinoAbilityDef(
            dinoId = DinoSkinId.RENO_CERATOPS,
            passiveTitle = "Trenó de Natal",
            passiveDesc = "Exclusivo de Dezembro: atrai Estrelas de Natal e +35% Âmbar + galope festivo!",
            furyTitle = "Chuva de Presentes",
            furyDesc = "Em 100% de Fúria: lança pacotes explosivos dourados e dropa Estrela de Natal + Âmbar!",
            loreStory = "Um Triceratops festivo com chifres de rena iluminados que surge apenas quando a neve mágica cai no vale pré-histórico!",
            previewStyle = PowerPreviewStyle.CHRISTMAS_GIFT,
        ),
        DinoAbilityDef(
            dinoId = DinoSkinId.FROST_REX,
            passiveTitle = "Hálito Glacial",
            passiveDesc = "Exclusivo de Dezembro: começa com Escudo de Gelo, +1 Vida e chance extra de Estrelas!",
            furyTitle = "Nevasca do Papai Rex",
            furyDesc = "Em 100% de Fúria: congela projéteis inimigos, cura Escudo e dispara cristais de gelo!",
            loreStory = "O rei dos dinossauros vestido para o inverno de dezembro! Protege as árvores iluminadas do Vale Nevado contra chefes rabugentos.",
            previewStyle = PowerPreviewStyle.FROST_NOVA,
        ),
    )

    val byDino: Map<DinoSkinId, DinoAbilityDef> = all.associateBy { it.dinoId }

    fun get(id: DinoSkinId): DinoAbilityDef = byDino[id] ?: all.first()
}
