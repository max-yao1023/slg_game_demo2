# CLAUDE.md

## 可用技能

本项目的技能安装在 `~/.claude/skills/` 目录下。

### 通过 SkillHub 安装新技能

```bash
# 安装技能到项目 (默认 ./skills/ 目录)
skillhub install <技能名>

# 然后复制到 Claude Code 能识别的目录
cp -r ./skills/<技能名>/ ~/.claude/skills/<技能名>/
```
