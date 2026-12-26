package com.llmhub.llmhub

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.llmhub.llmhub.viewmodels.VideoGeneratorViewModel

@Composable
fun VideoStudioScreen(vm: VideoGeneratorViewModel) {
    val models by vm.availableModels.collectAsStateWithLifecycle()
    val loaded by vm.loadedModel.collectAsStateWithLifecycle()
    val progress by vm.progress.collectAsStateWithLifecycle()

    var menu by remember { mutableStateOf(false) }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("AI VIDEO STUDIO", style = MaterialTheme.typography.headlineMedium)
            Text("Création vidéo par intelligence artificielle")

            HorizontalDivider()

            Text("MODÈLE IA", style = MaterialTheme.typography.titleMedium)

            Box {
                OutlinedButton(onClick = { menu = true }) {
                    Text(vm.selectedModel?.name ?: "Sélectionner un modèle")
                }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    models.orEmpty().forEach { model ->
                        DropdownMenuItem(
                            text = { Text(model.name) },
                            onClick = {
                                vm.selectModel(model)
                                menu = false
                            }
                        )
                    }
                }
            }

            Text("Moteur : ${vm.selectedBackend?.name ?: "Automatique"}")
            Text("Modèle chargé : ${loaded?.name ?: "Pas encore chargé"}")

            HorizontalDivider()

            Text("TON PROMPT", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
                value = vm.prompt,
                onValueChange = { vm.prompt = it },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4,
                label = { Text("Décris la vidéo que tu souhaites créer") }
            )

            Text("Nombre d'images : ${vm.numFrames}")
            Slider(
                value = vm.numFrames.toFloat(),
                onValueChange = { vm.updateFrames(it.toInt()) },
                valueRange = 9f..97f,
                steps = 10
            )

            Text("Vitesse : ${vm.fps} FPS")
            Slider(
                value = vm.fps.toFloat(),
                onValueChange = { vm.updateFps(it.toInt()) },
                valueRange = 8f..30f,
                steps = 10
            )

            Button(
                onClick = { vm.generate() },
                enabled = vm.canGenerate(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (vm.isGenerating) "Génération en cours..." else "GÉNÉRER LA VIDÉO")
            }

            if (vm.isBusy) {
                CircularProgressIndicator()
                Text("Le moteur IA travaille. Cela peut prendre du temps.")
                OutlinedButton(onClick = { vm.cancel() }) {
                    Text("Annuler")
                }
            }

            vm.loadError?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            vm.result?.let { result ->
                HorizontalDivider()
                Text("VIDÉO GÉNÉRÉE", style = MaterialTheme.typography.titleLarge)
                Text(result.videoFile.absolutePath)
                Button(
                    onClick = { vm.saveToGallery() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Enregistrer dans la galerie")
                }
            }
        }
    }
}
