@tool
extends EditorExportPlugin

const PLUGIN_NAME = "GodotPlayUpdate"
# Path to the AAR file relative to the project root
const AAR_PATH = "res://addons/GodotPlayUpdate/bin/GUpGotLib-release.aar"

func _get_name() -> String:
	return PLUGIN_NAME

func _supports_platform(platform: EditorExportPlatform) -> bool:
	return platform is EditorExportPlatformAndroid

func _get_android_libraries(platform: EditorExportPlatform, debug: bool) -> PackedStringArray:
	# Return the AAR path. Use separate debug/release AARs if you have them.
	if not FileAccess.file_exists(AAR_PATH):
		push_error("GodotPlayUpdate AAR not found at: ", AAR_PATH)
	return PackedStringArray([AAR_PATH])

func _get_android_dependencies(platform: EditorExportPlatform, debug: bool) -> PackedStringArray:
	# These dependencies are automatically added to the Gradle build
	return PackedStringArray([
		"com.google.android.play:app-update:2.1.0",
		"com.google.android.play:app-update-ktx:2.1.0"
	])
