<template>
  <div class="scan">
    <div class="grid-bg" />
    <div class="vf" aria-hidden="true">
      <i /><i /><i /><i />
      <span class="beam" />
    </div>
    <div class="scan-live"><slot /></div>
    <p class="cap"><slot name="caption">将二维码放入框内，或在下方手动输入编号</slot></p>
  </div>
</template>
