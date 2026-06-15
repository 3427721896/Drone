<!--模板区域： 应用的根组件，所有页面的父级容器 -->
<template>
  <router-view /> <!-- 根据当前URL动态渲染相应的页面 -->
</template>

<!--脚本区域：用于定义组件属性-->
<script>
export default {
  name: 'App' 
}
</script>