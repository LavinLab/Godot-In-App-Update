@tool
extends EditorPlugin

var export_plugin : EditorExportPlugin

func _enter_tree() -> void:
	export_plugin = preload("res://addons/GodotPlayUpdate/export_plugin.gd").new()
	add_export_plugin(export_plugin)
	# Add the main singleton for easy access in-game
	add_autoload_singleton("PlayUpdate", "res://addons/GodotPlayUpdate/play_update.gd")

func _exit_tree() -> void:
	remove_export_plugin(export_plugin)
	remove_autoload_singleton("PlayUpdate")
