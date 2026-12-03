export const CATEGORY_TABS = [
  { value: 'ALL', label: '全部品类' },
  { value: 'camera', label: '机身 / 电影机' },
  { value: 'lens', label: '镜头' },
  { value: 'light', label: '灯光' },
  { value: 'gimbal', label: '稳定器 / 航拍' },
  { value: 'mic', label: '收音' },
  { value: 'tripod', label: '三脚架' }
]

export function gearCategoryKind(item) {
  const text = `${item?.category || ''} ${item?.name || ''}`
  if (/镜/.test(text)) return 'lens'
  if (/灯|闪光|常亮/.test(text)) return 'light'
  if (/麦|收音/.test(text)) return 'mic'
  if (/脚架|三脚|支架/.test(text)) return 'tripod'
  if (/稳定|云台|航拍|飞行器/.test(text)) return 'gimbal'
  return 'camera'
}
