package com.renoagent
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {
 private lateinit var status: TextView
 private lateinit var task: EditText
 private lateinit var answer: TextView
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  val root=LinearLayout(this).apply { orientation=1; setPadding(28,32,28,24) }
  root.addView(TextView(this).apply { text="RenoAgent"; textSize=28f; setTextColor(0xff244777.toInt()) })
  root.addView(TextView(this).apply { text="云端 AI · 半自主手机助手" })
  status=TextView(this).apply { text="状态：等待配置"; setPadding(0,20,0,12) }; root.addView(status)
  task=EditText(this).apply { hint="输入任务，例如：帮我规划总结当前页面"; minLines=3; gravity=Gravity.TOP }; root.addView(task)
  val key=EditText(this).apply { hint="API Key"; inputType=129 }; root.addView(key)
  val endpoint=EditText(this).apply { hint="HTTPS Chat Completions 地址"; setText("https://api.openai.com/v1/chat/completions") }; root.addView(endpoint)
  val model=EditText(this).apply { hint="模型名称"; setText("gpt-4o-mini") }; root.addView(model)
  fun addButton(label:String, action:()->Unit) { root.addView(Button(this).apply { text=label; setOnClickListener { action() } }) }
  addButton("保存云端模型配置") {
   if (!endpoint.text.toString().startsWith("https://")) status.text="必须使用 HTTPS 地址"
   else { getSharedPreferences("agent",MODE_PRIVATE).edit().putString("key",key.text.toString().trim()).putString("endpoint",endpoint.text.toString().trim()).putString("model",model.text.toString().trim()).apply(); status.text="配置已保存在本机" }
  }
  addButton("打开无障碍服务设置") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
  addButton("分析任务（只生成计划，不自动操作）") {
   val p=task.text.toString().trim(); val pref=getSharedPreferences("agent",MODE_PRIVATE)
   val k=pref.getString("key","").orEmpty(); val ep=pref.getString("endpoint","").orEmpty(); val m=pref.getString("model","gpt-4o-mini").orEmpty()
   if(p.isBlank()||k.isBlank()||ep.isBlank()) status.text="请填写任务并保存 API 配置"
   else { status.text="正在请求云端 AI…"; lifecycleScope.launch { try { val out=withContext(Dispatchers.IO){CloudBrain(ep,k,m).ask(p)}; answer.text=out; status.text="分析完成：此版本仅生成计划" } catch(e:Exception){status.text="请求失败："+(e.message ?: "未知错误")} } }
  }
  answer=TextView(this).apply { text="AI 计划显示在这里"; textSize=15f; setPadding(0,16,0,12) }; root.addView(answer)
  setContentView(ScrollView(this).apply { addView(root) })
 }
}
