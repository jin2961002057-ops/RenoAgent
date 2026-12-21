package com.renoagent
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class CloudBrain(private val endpoint:String, private val apiKey:String, private val model:String) {
 private val client=OkHttpClient.Builder().connectTimeout(20,TimeUnit.SECONDS).readTimeout(60,TimeUnit.SECONDS).build()
 fun ask(userTask:String):String {
  require(endpoint.startsWith("https://")) { "请使用 HTTPS API 地址" }
  val sys="""你是 RenoAgent 的任务规划模块。只输出安全、可审查的操作计划，不得声称已经操作手机。把任务拆成步骤，标记发送消息、提交表单、删除数据、付款等外部后果。关键操作必须等待用户明确确认。不得绕过系统权限、锁屏、验证码或支付确认。用中文回答。"""
  val body=JSONObject().put("model",model).put("temperature",0.2).put("messages",JSONArray()
   .put(JSONObject().put("role","system").put("content",sys))
   .put(JSONObject().put("role","user").put("content",userTask)))
  val req=Request.Builder().url(endpoint).header("Authorization","Bearer $apiKey")
   .post(body.toString().toRequestBody("application/json; charset=utf-8".toMediaType())).build()
  client.newCall(req).execute().use { r ->
   val raw=r.body?.string().orEmpty()
   if(!r.isSuccessful) throw IllegalStateException("HTTP ${r.code}: ${raw.take(300)}")
   return JSONObject(raw).getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content")
  }
 }
}
