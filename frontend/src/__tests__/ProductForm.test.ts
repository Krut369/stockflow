import { describe, expect, it } from 'vitest'
import { mount } from '@vue/test-utils'
import ProductForm from '../components/ProductForm.vue'
import { ApiError } from '../api/client'
import type { Product, ProductInput } from '../api/types'

const categories = [{ id: 1, name: 'Electronics' }]

describe('ProductForm', () => {
  it('emits the entered product, trimming an empty description to null', async () => {
    const wrapper = mount(ProductForm, { props: { categories } })
    const inputs = wrapper.findAll('input')
    await inputs[0].setValue('EL-9')
    await inputs[1].setValue('Webcam')
    await inputs[2].setValue('49.5')
    await wrapper.find('select').setValue(1)
    await wrapper.find('form').trigger('submit')

    const [input] = wrapper.emitted<[ProductInput]>('save')![0]
    expect(input).toMatchObject({ sku: 'EL-9', name: 'Webcam', unitPrice: 49.5, categoryId: 1, description: null })
  })

  it('hides opening stock when editing an existing product', () => {
    const product: Product = {
      id: 3, sku: 'EL-3', name: 'Monitor', description: null, categoryId: null, categoryName: null,
      unitPrice: 200, quantity: 4, reorderLevel: 2, lowStock: false, updatedAt: new Date().toISOString(),
    }
    const wrapper = mount(ProductForm, { props: { categories, product } })

    expect(wrapper.text()).not.toContain('Opening stock')
    expect(wrapper.text()).toContain('Save changes')
  })

  it('shows server field errors next to the fields', async () => {
    const wrapper = mount(ProductForm, { props: { categories } })
    wrapper.vm.showError(new ApiError(400, 'Validation failed', { sku: 'is already in use' }))
    await wrapper.vm.$nextTick()

    expect(wrapper.text()).toContain('SKU is already in use')
  })
})
